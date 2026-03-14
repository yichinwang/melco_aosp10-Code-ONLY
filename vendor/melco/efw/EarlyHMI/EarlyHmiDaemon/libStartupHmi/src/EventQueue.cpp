/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventQueue.h"

#include <stdint.h>
#include <time.h>

#include "Event.h"
#include "TouchEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void EventQueue::waitForNextEvent()
{
    std::unique_lock<std::mutex> lock(m_Mutex);

    while (m_EventQueue.empty()) {
        mEventPosted.wait(lock);
    }
}

std::unique_ptr<Event> EventQueue::getNextEvent()
{
    std::unique_ptr<Event> event = nullptr;

    m_Mutex.lock();

    if (!m_EventQueue.empty()) {
        event = std::move(m_EventQueue.front());
        m_EventQueue.pop();
    }

    m_Mutex.unlock();

    return event;
}  // LCOV_EXCL_LINE

void EventQueue::postEvent(std::unique_ptr<Event> event)
{
    if (event != nullptr) {
        m_Mutex.lock();

        m_EventQueue.push(std::move(event));

        mEventPosted.notify_all();

        m_Mutex.unlock();
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
