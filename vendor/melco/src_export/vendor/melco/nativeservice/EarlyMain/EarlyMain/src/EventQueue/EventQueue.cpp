/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventQueue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

void EventQueue::onEventReceived(common::InEarlyMainEvent event)
{
    {
        const std::lock_guard<std::mutex> lock(mMutex);
        mQueue.push(event);
    }

    mCondVar.notify_one();
}

common::InEarlyMainEvent EventQueue::getEvent()
{
    std::unique_lock<std::mutex> lock(mMutex);
    mCondVar.wait(lock, [this] { return !mQueue.empty(); });

    const auto ret = mQueue.front();
    mQueue.pop();

    lock.unlock();

    return ret;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
