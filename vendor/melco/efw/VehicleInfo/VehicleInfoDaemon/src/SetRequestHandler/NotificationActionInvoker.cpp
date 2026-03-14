/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test due to
// multithreading.

#include "NotificationActionInvoker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

NotificationActionInvoker::NotificationActionInvoker(std::function<void()>& action)
    : mAction{action}
    , mRunning{true}
    , mThread{&NotificationActionInvoker::mainloop, this}
{
}

NotificationActionInvoker::~NotificationActionInvoker()
{
    stop();
    if (mThread.joinable()) {
        mThread.join();
    }
}

void NotificationActionInvoker::notify() { mCondVar.notify_all(); }

void NotificationActionInvoker::mainloop()
{
    while (true) {
        std::unique_lock<std::mutex> lock(mMutex);
        mCondVar.wait(lock);

        if (!mRunning.load()) {
            break;
        }

        mAction();
    }
}

void NotificationActionInvoker::stop()
{
    mRunning = false;
    mCondVar.notify_all();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
