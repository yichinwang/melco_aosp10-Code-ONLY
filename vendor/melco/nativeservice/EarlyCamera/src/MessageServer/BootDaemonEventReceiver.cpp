/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonEventReceiver.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

BootDaemonEventReceiver::BootDaemonEventReceiver(
    std::unique_ptr<IInternalEventPusher> internalEventPusher)
    : mInternalEventPusher{std::move(internalEventPusher)}
{
}

void BootDaemonEventReceiver::onEventReceived(EInternalEvent event)
{
    if (event == EInternalEvent::BootDaemonSubscribed && mInternalEventPusher)
        mInternalEventPusher->pushEvent(event);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
