/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdHmiSubscription.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

VpdHmiSubscription::VpdHmiSubscription(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void VpdHmiSubscription::onHMIEvent(vpdcommon::EHmiEvent hmiEvent)
{
    switch (hmiEvent) {
    case vpdcommon::EHmiEvent::HmiEventVpsReady:
        mEventReceiver.onEventReceived(common::InBootdEvent::vpsReady);
        MLOGI(LogFuncId::BOOTD, LogId::VpdHmiSubscription_vpsReady_sent);
        break;
    case vpdcommon::EHmiEvent::EndEarlyHmi:
        mEventReceiver.onEventReceived(common::InBootdEvent::endEarlyHmi);
        MLOGI(LogFuncId::BOOTD, LogId::VpdHmiSubscription_endEarlyHmi_sent);
        break;
    case vpdcommon::EHmiEvent::ForcedCompletionEarlyServices:
        mEventReceiver.onEventReceived(common::InBootdEvent::forcedCompletionEarlyServices);
        MLOGI(LogFuncId::BOOTD, LogId::VpdHmiSubscription_forcedCompletionEarlyServices_sent);
        break;
    default:
        MLOGW(LogFuncId::BOOTD, LogId::VpdHmiSubscription_Unknown_EHmiEvent_received);
        break;
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
