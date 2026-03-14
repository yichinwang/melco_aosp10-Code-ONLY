/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyTimerManager.h"
#include "IVehicleConfigReader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

namespace {
template <typename F>
class LooperCallback : public android::LooperCallback {
public:
    LooperCallback(F functor)
        : mFunctor(std::move(functor))
    {
    }

    virtual int handleEvent(int, int, void*) override
    {
        mFunctor();
        return 0;  // unregister timer since our timers are "one-shot"
    }

private:
    F mFunctor;
};

template <typename F>
android::sp<android::LooperCallback> makeLooperCallback(F functor)
{
    return new LooperCallback<F>(std::move(functor));
}
}  // namespace

KeyTimerManager::KeyTimerManager()
    : mStopFlag(false)
{
    mThread = std::thread([this] {
        mLooper = android::Looper::prepare(0);
        while (!mStopFlag) {
            mLooper->pollAll(-1);
        }
    });
}

KeyTimerManager::~KeyTimerManager()
{
    if (mThread.joinable()) {
        mStopFlag = true;
        mLooper->wake();
        mThread.join();
    }
}

void KeyTimerManager::addTimer(KeyUniqueId keyUniqueId,
                               std::chrono::milliseconds timeout,
                               std::function<void()> callback)
{
    auto insertResult = mTimers.insert({keyUniqueId, Timer(timeout)});
    if (insertResult.second) {
        mLooper->addFd(insertResult.first->second.getFileDescriptor(),
                       android::Looper::POLL_CALLBACK, android::Looper::EVENT_INPUT,
                       makeLooperCallback(std::move(callback)), nullptr);
    }
}

void KeyTimerManager::removeTimer(KeyUniqueId keyUniqueId, bool& isExpired)
{
    auto it = mTimers.find(keyUniqueId);
    if (it != mTimers.end()) {
        Timer& timer = it->second;
        isExpired = timer.isExpired();
        if (!isExpired) {
            mLooper->removeFd(timer.getFileDescriptor());
        }
        mTimers.erase(it);
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
