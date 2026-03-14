/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UserStatusHandler.h"

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

UserStatusHandler::UserStatusHandler(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void UserStatusHandler::onValueChanged(const std::string& value)
{
    const std::string USER_OFF = "0";
    const std::string USER_ON = "1";

    if (value == USER_OFF) {
        common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[VCPU->EMAIN]: user status OFF");
        mEventReceiver.onEventReceived(common::InEarlyMainEvent::userStatus_Off);
    }
    else if (value == USER_ON) {
        common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[VCPU->EMAIN]: user status ON");
        mEventReceiver.onEventReceived(common::InEarlyMainEvent::userStatus_On);
    }
    else {
        common::EarlyLogW(
            EARLYMAIN_TAG,
            "EARLYMAIN_EVENT[VCPU->EMAIN]: UserStatusHandler: unrecognized value '%s'",
            value.c_str());
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
