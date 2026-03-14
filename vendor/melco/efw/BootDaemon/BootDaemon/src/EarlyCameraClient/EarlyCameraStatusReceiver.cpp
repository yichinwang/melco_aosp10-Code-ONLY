/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraStatusReceiver.h"

#include <BootDaemonLog.h>
#include <IEventReceiver.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyCameraStatusReceiver::EarlyCameraStatusReceiver(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void EarlyCameraStatusReceiver::cameraStatusOn()
{
    MLOGI(LogFuncId::BOOTD, LogId::EarlyCameraReceiver_receivedEvent,
          common::inBootdEventToStr(common::InBootdEvent::earlyCamera_On));
    mEventReceiver.onEventReceived(common::InBootdEvent::earlyCamera_On);
}

void EarlyCameraStatusReceiver::cameraStatusOff()
{
    MLOGI(LogFuncId::BOOTD, LogId::EarlyCameraReceiver_receivedEvent,
          common::inBootdEventToStr(common::InBootdEvent::earlyCamera_Off));
    mEventReceiver.onEventReceived(common::InBootdEvent::earlyCamera_Off);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
