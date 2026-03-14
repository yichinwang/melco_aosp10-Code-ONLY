/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ErrorDispatcher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ErrorDispatcher::ErrorDispatcher()
    : mStarted{false}
{
}

ErrorDispatcher::~ErrorDispatcher() { stop(); }

void ErrorDispatcher::start()
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (!mStarted) {
        mStarted = true;
        if (!mThread) {
            mThread = std::make_unique<std::thread>(&ErrorDispatcher::run, this);
        }
    }
}

void ErrorDispatcher::stop()
{
    bool started = false;

    {
        std::lock_guard<std::mutex> lock(mMutex);
        mWaitTime = std::chrono::milliseconds::zero();
        started = mStarted;
        mStarted = false;
    }

    mCondVar.notify_all();

    if (started && mThread && mThread->joinable()) {
        mThread->join();
        mThread.reset();
    }
}

void ErrorDispatcher::reset()
{
    std::lock_guard<std::mutex> lock(mMutex);
    mTimeout = mWaitTime + std::chrono::high_resolution_clock::now();
    mWaitTime = mWaitTime - std::chrono::duration_cast<std::chrono::milliseconds>(
                                mTimeout - std::chrono::high_resolution_clock::now());
}

bool ErrorDispatcher::isStarted() const
{
    bool result = false;

    std::lock_guard<std::mutex> lock(mMutex);
    result = mStarted;

    return result;
}

bool ErrorDispatcher::doTimedTask(std::chrono::milliseconds timeout, IErrorDispatcher::Task task)
{
    bool result{false};
    {
        std::lock_guard<std::mutex> lock{mMutex};
        if (!mTask) {
            mTask = std::make_unique<Task>(task);
            mWaitTime = timeout;
            mTimeout = mWaitTime + std::chrono::high_resolution_clock::now();
            result = true;
        }
    }
    if (result)
        mCondVar.notify_all();

    return result;
}

void ErrorDispatcher::run()
{
    bool started = false;

    {
        std::lock_guard<std::mutex> lock(mMutex);
        started = mStarted;
    }

    while (started) {
        std::unique_lock<std::mutex> lock(mMutex);

        mCondVar.wait(lock, [this] { return (!mStarted || mTask != nullptr); });

        std::this_thread::sleep_for(mWaitTime);

        auto now = std::chrono::high_resolution_clock::now();

        started = mStarted;

        if (mTimeout <= now && mTask) {
            if (started) {
                (*mTask)();
            }

            mTask.reset();
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
