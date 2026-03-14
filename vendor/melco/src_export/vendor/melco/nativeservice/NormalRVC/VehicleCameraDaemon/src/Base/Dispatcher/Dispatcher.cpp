/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Dispatcher.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <algorithm>
#include <mutex>
#include <vector>

using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

Dispatcher::Dispatcher()
    : mCallbackId{0}
    , mStarted{false}
{
    mThread = std::thread{&Dispatcher::mainLoop, this};
}

Dispatcher::~Dispatcher() { Stop(); }

Dispatcher::Handle Dispatcher::RunAsync(Callback callback) { return RunAsync(0us, callback); }

Dispatcher::Handle Dispatcher::RunAsync(std::chrono::microseconds timeout, Callback callback)
{
    Handle handle{};
    {
        std::lock_guard<ConditionVariable> lock(mCondVar);

        if (std::numeric_limits<Handle>::max() - mCallbackId < 1) {
            mCallbackId = 0;
            // its ok to start over as we dont need no keep so many callbacks
            MLOGI(LogFuncId::NRVC, LogId::Dispatcher_CallbackIdOverflow);
        }
        else {
            ++mCallbackId;
        }

        handle = mCallbackId;
        mTimedCallbacks.emplace(std::make_pair(
            handle, TimedCallback{std::chrono::steady_clock::now() + timeout, callback}));
    }
    mCondVar.notify_all();

    return handle;
}

void Dispatcher::RemoveAsyncTask(IDispatcher::Handle handle)
{
    std::lock_guard<ConditionVariable> lock(mCondVar);
    mTimedCallbacks.erase(handle);
}

void Dispatcher::Stop()
{
    RunAsync(0s, [this] { mStarted = false; });
    mCondVar.notify_all();
    if (mThread.joinable()) {
        mThread.join();
    }
}

void Dispatcher::mainLoop()
{
    mStarted = true;
    while (mStarted.load()) {
        std::unique_lock<ConditionVariable> lock(mCondVar);

        /*
         * setup maximum possible timeout for infinite waiting
         * if list of timed callbacks is empty
         */
        TimedCallback minTimedCallback{TimePoint::max(), []() {}};

        if (!mTimedCallbacks.empty()) {
            minTimedCallback =
                std::min_element(
                    mTimedCallbacks.begin(), mTimedCallbacks.end(),
                    [](const Callbacks::value_type& ltc, const Callbacks::value_type& rtc) {
                        return ltc.second.timepoint < rtc.second.timepoint;
                    })
                    ->second;
        }
        if (mCondVar.wait_until(minTimedCallback.timepoint) == ETIMEDOUT) {
            std::vector<TimedCallback> callbacksToInvoke;
            std::vector<Callbacks::key_type> keys;

            for (auto& node : mTimedCallbacks) {
                if (node.second.timepoint <= minTimedCallback.timepoint) {
                    callbacksToInvoke.push_back(node.second);
                    keys.push_back(node.first);
                }
            }

            for (auto& key : keys) {
                mTimedCallbacks.erase(key);
            }
            lock.unlock();

            for (auto& timedCallback : callbacksToInvoke) {
                timedCallback.callback();
            }
        }
    }

    std::lock_guard<ConditionVariable> lock(mCondVar);
    mTimedCallbacks.clear();
}

std::thread::id Dispatcher::getThreadId() const { return mThread.get_id(); }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
