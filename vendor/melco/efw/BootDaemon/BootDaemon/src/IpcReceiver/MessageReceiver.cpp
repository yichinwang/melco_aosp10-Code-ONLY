/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"

#include <ClientType.h>

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

MessageReceiver::MessageReceiver(IEventReceiver& eventReceiver,
                                 ISubscriptionManager& subscriptionManager)
    : mEventReceiver{eventReceiver}
    , mSubscriptionManager{subscriptionManager}
{
}

void MessageReceiver::onMessageReady(ClientId clientId, common::InBootdEvent event)
{
    MLOGI(LogFuncId::BOOTD, LogId::MessageReceiver_onMessageReady,
          (inBootdEventToStr(event) + std::string{" from "} + clientId.toString()).c_str());

    using common::InBootdEvent;
    if ((event == InBootdEvent::earlyHmiSubscribed) ||
        (event == InBootdEvent::cameraDaemonSubscribed)) {
        mSubscriptionManager.onSubscribe(clientId, event);
    }

    mEventReceiver.onEventReceived(event);

    const std::string clientName = clientTypeToStr(mSubscriptionManager.getClientType(clientId));

    MLOGI(LogFuncId::BOOTD, LogId::MessageReceiver_eventReceivedFrom,
          (clientName + "->BOOTD]: received " + common::inBootdEventToStr(event)).c_str());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
