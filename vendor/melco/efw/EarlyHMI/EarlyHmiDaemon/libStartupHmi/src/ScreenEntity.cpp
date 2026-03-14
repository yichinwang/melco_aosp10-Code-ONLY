/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ScreenEntity.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void ScreenEntity::activate()
{
    auto it = m_stateChangeListenerMap.find(screenconsts::ACTIVATE);
    if (it != m_stateChangeListenerMap.end() && it->second != nullptr) {
        it->second();
    }
}

void ScreenEntity::deactivate()
{
    auto it = m_stateChangeListenerMap.find(screenconsts::DEACTIVATE);
    if (it != m_stateChangeListenerMap.end() && it->second != nullptr) {
        it->second();
    }
}

void ScreenEntity::notifyEvent(std::shared_ptr<Event> event)
{
    if (event->getEventType() != Event::EventType_ExternalEvent) {
        return;
    }
    std::shared_ptr<ExternalEvent> externalEvent = std::static_pointer_cast<ExternalEvent>(event);
    auto it = m_externalEventListenerMap.find(externalEvent->getEventId());
    if (it != m_externalEventListenerMap.end() && it->second != nullptr) {
        it->second(externalEvent);
    }
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
