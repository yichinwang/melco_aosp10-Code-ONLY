/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExitEvent.h"

#include <string>

#include "StartupHmiGlobal.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

ExitEvent::ExitEvent()
    : Event(Event::EventType_ExitEvent)
{
}

const char* ExitEvent::toString()
{
    m_EventTypeName = "ExitEvent";

    return m_EventTypeName.c_str();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
