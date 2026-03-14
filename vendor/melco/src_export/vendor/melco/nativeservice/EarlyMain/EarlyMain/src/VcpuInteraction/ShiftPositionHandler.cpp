/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftPositionHandler.h"

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ShiftPositionHandler::ShiftPositionHandler(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void ShiftPositionHandler::onValueChanged(const std::string& value)
{
    const std::string REVERSE_OFF = "0";
    const std::string REVERSE_ON = "1";

    if (value == REVERSE_OFF) {
        common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[VCPU->EMAIN]: shiftPosition OFF");
        mEventReceiver.onEventReceived(common::InEarlyMainEvent::reverseGear_Off);
    }
    else if (value == REVERSE_ON) {
        common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[VCPU->EMAIN]: shiftPosition ON");
        mEventReceiver.onEventReceived(common::InEarlyMainEvent::reverseGear_On);
    }
    else {
        common::EarlyLogW(
            EARLYMAIN_TAG,
            "EARLYMAIN_EVENT[VCPU->EMAIN]: ShiftPositionHandler: unrecognized value '%s'",
            value.c_str());
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
