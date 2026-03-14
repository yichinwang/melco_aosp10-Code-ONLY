/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyServicesReceiver.h"

#include <BootDaemonLog.h>
#include <IEventReceiver.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyServicesReceiver::EarlyServicesReceiver(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void EarlyServicesReceiver::earlyServicesFinished()
{
    MLOGI(LogFuncId::BOOTD, LogId::EarlyServicesReceiver_receivedEvent,
          common::inBootdEventToStr(common::InBootdEvent::earlyServicesFinished));
    mEventReceiver.onEventReceived(common::InBootdEvent::earlyServicesFinished);
}

void EarlyServicesReceiver::earlyServicesFinishedStartupAndSplash()
{
    MLOGI(LogFuncId::BOOTD, LogId::EarlyServicesReceiver_receivedEvent,
          common::inBootdEventToStr(common::InBootdEvent::earlyServicesFinishedStartupAndSplash));
    mEventReceiver.onEventReceived(common::InBootdEvent::earlyServicesFinishedStartupAndSplash);
}

void EarlyServicesReceiver::earlyServicesFinishedStartupAnimDisplayed()
{
    MLOGI(
        LogFuncId::BOOTD, LogId::EarlyServicesReceiver_receivedEvent,
        common::inBootdEventToStr(common::InBootdEvent::earlyServicesFinishedStartupAnimDisplayed));
    mEventReceiver.onEventReceived(common::InBootdEvent::earlyServicesFinishedStartupAnimDisplayed);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
