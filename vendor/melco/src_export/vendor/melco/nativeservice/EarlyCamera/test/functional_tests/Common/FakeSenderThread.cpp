/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FakeSenderThread.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

FakeSenderThread::FakeSenderThread()
    : mIsStarted{false}
    , mThread{nullptr}
{
}

FakeSenderThread::~FakeSenderThread() { stop(); }

void FakeSenderThread::run()
{
    while (mIsStarted.load()) {
        std::unique_lock<std::mutex> lock(mMutex);

        mCondVar.wait(lock, [this] { return (!mIsStarted.load() || !mTasks.empty()); });

        if (!mTasks.empty()) {
            auto task = mTasks.front();
            std::this_thread::sleep_for(task.first);
            task.second();
            mTasks.pop();
        }
    }

    mTasks = {};
}

void FakeSenderThread::stop()
{
    std::lock_guard<std::mutex> lock(mMutexStartStop);

    if (mIsStarted) {
        mIsStarted = false;

        mCondVar.notify_all();

        if (mThread && mThread->joinable()) {
            mThread->join();
            mThread.reset();
        }
    }
}

void FakeSenderThread::start()
{
    std::lock_guard<std::mutex> lock(mMutexStartStop);

    if (!mThread && !mIsStarted.load()) {
        mIsStarted = true;
        mThread = std::make_unique<std::thread>(&FakeSenderThread::run, this);
    }
}

void FakeSenderThread::doTask(std::function<void()>&& task, std::chrono::milliseconds timeSend)
{
    std::lock_guard<std::mutex> lock{mMutex};
    mTasks.push(Task(timeSend, task));
    mCondVar.notify_all();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
