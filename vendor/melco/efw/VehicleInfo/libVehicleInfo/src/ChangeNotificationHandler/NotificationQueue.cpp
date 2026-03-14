/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotificationQueue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

bool NotificationQueue::waitNotEmpty()
{
    std::unique_lock<std::mutex> lock(mMutex);
    bool result{true};
    if (mQueue.empty()) {
        mCond.wait(lock);
        result = !mQueue.empty();
    }
    return result;
}

void NotificationQueue::handle(const common::CyclicNotification& notification)
{
    {
        std::unique_lock<std::mutex> lock(mMutex);
        mQueue.push(notification);
    }
    mCond.notify_one();
}

common::CyclicNotification NotificationQueue::readQueue()
{
    std::unique_lock<std::mutex> lock(mMutex);
    auto result = mQueue.front();
    mQueue.pop();
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

void NotificationQueue::stop() { mCond.notify_one(); }

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
