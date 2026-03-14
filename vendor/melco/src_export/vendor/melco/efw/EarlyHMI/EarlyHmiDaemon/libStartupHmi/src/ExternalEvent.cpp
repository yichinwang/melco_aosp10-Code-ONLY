/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <string>

#include "ExternalEvent.h"

#include "app_consts.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

const char* ExternalEvent::toString()
{
    namespace appconsts = impl::appconsts;

    switch (m_eventId) {
    case appconsts::EVENT_ID_NOTIFY_EARLY_HMI_READY:
        m_EventTypeName = "NOTIFY_EARLY_HMI_READY";
        break;

    case appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT:
        m_EventTypeName = "DISCLAIMER_SHOW_ACCEPT";
        break;

    case appconsts::EVENT_ID_DISCLAIMER_IS_READY_TO_END:
        m_EventTypeName = "DISCLAIMER_IS_READY_TO_END";
        break;

    case appconsts::EVENT_ID_SPLASH_SCREEN_DISPLAY_END:
        m_EventTypeName = "SPLASH_SCREEN_DISPLAY_END";
        break;

    case appconsts::EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END:
        m_EventTypeName = "SHUTDOWN_SCREEN_DISPLAY_END";
        break;

    case appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION:
        m_EventTypeName = "CANCEL_SHUTDOWN_ANIMATION";
        break;

    case appconsts::EVENT_ID_END_SCREEN:
        m_EventTypeName = "END_SCREEN";
        break;

    case appconsts::EVENT_ID_REFRESH:
        m_EventTypeName = "REFRESH";
        break;

    case appconsts::EVENT_ID_HIDE_SCREEN:
        m_EventTypeName = "HIDE_TOUCH_SCREEN";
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
