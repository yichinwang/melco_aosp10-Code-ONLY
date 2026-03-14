/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/Dispatcher/SequentialDispatcher.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;
using namespace std::chrono_literals;

SequentialDispatcher::SequentialDispatcher()
    : mIsRunning{true}
{
    mThread = std::thread{&SequentialDispatcher::threadFunc, this};
}

SequentialDispatcher::~SequentialDispatcher() { Stop(); }

IDispatcher::Handle SequentialDispatcher::RunAsync(Callback callback)
{
    {
        std::lock_guard<std::mutex> guard{mMutex};
        mWriteBuffer.emplace_back(std::move(callback));
    }
    mCondVar.notify_one();
    return 0;
}

IDispatcher::Handle SequentialDispatcher::RunAsync(std::chrono::microseconds delay,
                                                   Callback callback)
{
    if (delay == 0us) {
        RunAsync(std::move(callback));
    }
    else {
        MLOGE(LogFuncId::NRVC,
              LogId::SequentialDispatcher_RunAsync_delayed_tasks_are_not_supported);
    }
    return 0;
}

void SequentialDispatcher::RemoveAsyncTask(Handle)
{
    MLOGE(LogFuncId::NRVC,
          LogId::SequentialDispatcher_RemoveAsyncTask_removing_task_is_not_supported);
}

void SequentialDispatcher::Stop()
{
    RunAsync([this] { mIsRunning = false; });
    if (mThread.joinable())
        mThread.join();
}

std::thread::id SequentialDispatcher::getThreadId() const { return mThread.get_id(); }

void SequentialDispatcher::threadFunc()
{
    std::vector<Callback> readBuffer;
    while (mIsRunning) {
        {
            std::unique_lock<std::mutex> lock{mMutex};
            if (mWriteBuffer.empty())
                mCondVar.wait(lock, [this] { return !(mIsRunning && mWriteBuffer.empty()); });
            std::swap(readBuffer, mWriteBuffer);
        }

        for (auto& callback : readBuffer) {
            callback();
            if (!mIsRunning)
                break;
        }

        readBuffer.clear();
    }
}
