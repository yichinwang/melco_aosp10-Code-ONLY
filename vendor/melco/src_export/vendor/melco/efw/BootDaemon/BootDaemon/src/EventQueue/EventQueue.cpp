/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventQueue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

void EventQueue::onEventReceived(common::InBootdEvent event)
{
    {
        std::lock_guard<std::mutex> lock(mMutex);
        mQueue.push(event);
    }

    mCondVar.notify_one();
}

common::InBootdEvent EventQueue::getEvent()
{
    std::unique_lock<std::mutex> lock(mMutex);
    mCondVar.wait(lock, [this] { return !mQueue.empty(); });

    auto ret = mQueue.front();
    mQueue.pop();

    lock.unlock();

    return ret;
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
