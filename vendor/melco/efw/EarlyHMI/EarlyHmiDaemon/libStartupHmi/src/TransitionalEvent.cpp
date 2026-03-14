/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TransitionalEvent.h"

#include <string>

#include "app_consts.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

TransitionalEvent::TransitionalEvent(uint32_t screenId)
    : Event(Event::EventType_TranstionalEvent)
    , m_screenId(screenId)
{
}

const char* TransitionalEvent::toString()
{
    namespace appconsts = impl::appconsts;

    switch (m_screenId) {
    case appconsts::SCREEN_ID_STARTUP_ANIMATION:
        m_EventTypeName = "SHOW STARTUP_ANIMATION";
        break;

    case appconsts::SCREEN_ID_SPLASH:
        m_EventTypeName = "SHOW SPLASH";
        break;

    case appconsts::SCREEN_ID_DISCLAIMER:
        m_EventTypeName = "SHOW DISCLAIMER";
        break;

    case appconsts::SCREEN_ID_SHUTDOWN_ANIMATION:
        m_EventTypeName = "SHOW SHUTDOWN_ANIMATION";
        break;

    case appconsts::SCREEN_ID_SIMPLE_HMI:
        m_EventTypeName = "SHOW SIMPLE_HMI";
        break;

    case appconsts::SCREEN_ID_BLACK:
        m_EventTypeName = "SHOW BLACK SCREEN";
        break;

    case appconsts::SCREEN_ID_TRANSPARENT:
        m_EventTypeName = "SHOW TRANSPARENT SCREEN";
        break;

    case appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT:
        m_EventTypeName = "SHOW DISCLAIMER_WITH_ACCEPT";
        break;

    default:
        m_EventTypeName = "Unknown Event";
    }

    return m_EventTypeName.c_str();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
