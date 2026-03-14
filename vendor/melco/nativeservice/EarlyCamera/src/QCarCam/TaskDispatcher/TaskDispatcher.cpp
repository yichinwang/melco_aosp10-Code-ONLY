/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TaskDispatcher.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

TaskDispatcher::TaskDispatcher()
    : mStarted{false}
{
}

TaskDispatcher::~TaskDispatcher() { stop(); }

void TaskDispatcher::start()
{
    if (!mStarted.load()) {
        mStarted = true;
        if (!mThread) {
            mThread = std::make_unique<std::thread>(&TaskDispatcher::run, this);
        }
    }
}

void TaskDispatcher::stop()
{
    mWaitTime = std::chrono::milliseconds::zero();
    mStarted = false;

    mCondVar.notify_all();

    if (mThread && mThread->joinable()) {
        mThread->join();
        mThread.reset();
    }
}

void TaskDispatcher::reset()
{
    mWaitTime = mScheduledTime - std::chrono::duration_cast<std::chrono::milliseconds>(
                                     mTimeout.load() - std::chrono::high_resolution_clock::now());
    mTimeout = mScheduledTime + std::chrono::high_resolution_clock::now();
}

bool TaskDispatcher::isStarted() const { return mStarted.load(); }

bool TaskDispatcher::doTimedTask(std::chrono::milliseconds timeout, ITaskDispatcher::Task task)
{
    bool result{false};
    {
        std::lock_guard<std::mutex> lock{mMutex};
        if (!mTask) {
            EarlyLogI("TaskDispatcher::doTimedTask: task created\n");
            mTask = std::make_unique<Task>(task);
            mScheduledTime = timeout;
            mWaitTime = mScheduledTime;
            mTimeout = mScheduledTime + std::chrono::high_resolution_clock::now();
            result = true;
        }
    }
    if (result)
        mCondVar.notify_all();

    return result;
}

void TaskDispatcher::run()
{
    while (mStarted.load()) {
        std::unique_lock<std::mutex> lock(mMutex);

        mCondVar.wait(lock, [this] { return (!mStarted.load() || mTask != nullptr); });

        std::this_thread::sleep_for(mWaitTime.load());

        auto now = std::chrono::high_resolution_clock::now();

        if (mTimeout.load() <= now && mTask) {
            (*mTask)();
            mTask.reset();
        }
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
