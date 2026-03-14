/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UserStatusHandler.h"

#include "BootDaemonLog.h"
#include <IEventReceiver.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

UserStatusHandler::UserStatusHandler(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void UserStatusHandler::onValueChanged(const std::string& value)
{
    constexpr auto USER_OFF = "0";
    constexpr auto USER_ON = "1";

    if (value == USER_OFF) {
        MLOGI(LogFuncId::BOOTD, LogId::UserStatusHandler_off);
        mEventReceiver.onEventReceived(common::InBootdEvent::userStatus_off);
    }
    else if (value == USER_ON) {
        MLOGI(LogFuncId::BOOTD, LogId::UserStatusHandler_on);
        mEventReceiver.onEventReceived(common::InBootdEvent::userStatus_on);
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::UserStatusHandler_unrecognized_value, value.c_str());
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
