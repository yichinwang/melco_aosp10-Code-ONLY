/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchEvent.h"

#include <string>

#include "StartupHmiGlobal.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

TouchEvent::TouchEvent(Action action, uint32_t posX, uint32_t posY, unsigned long time)
    : Event(Event::EventType_TouchEvent)
    , m_Action(action)
    , m_PosX(posX)
    , m_PosY(posY)
    , m_Time(time)
{
}

const char* TouchEvent::toString()
{
    std::string eventType = "Unknown";

    m_EventTypeName += "TouchEvent Action(";

    switch (m_Action) {
    case ACTION_BUTTON_PRESS:
        eventType = "Press";
        break;

    case ACTION_BUTTON_RELEASE:
        eventType = "Release";
        break;
    }

    m_EventTypeName += eventType.c_str();
    m_EventTypeName += "), ";
    m_EventTypeName += "Pos(";
    m_EventTypeName += std::to_string(m_PosX);
    m_EventTypeName += ", ";
    m_EventTypeName += std::to_string(m_PosY);
    m_EventTypeName += "), ";
    m_EventTypeName += "Time(";
    m_EventTypeName += std::to_string(m_Time);
    m_EventTypeName += ")";

    return m_EventTypeName.c_str();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
