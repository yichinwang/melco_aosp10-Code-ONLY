/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/MessageReceiver.h"
#include "MessageServer/ClientType.h"
#include <LogConstants.h>

#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

MessageReceiver::MessageReceiver(IEventReceiver& eventReceiver,
                                 ISubscriptionManager& subscriptionManager)
    : mEventReceiver{eventReceiver}
    , mSubscriptionManager{subscriptionManager}
{
}

void MessageReceiver::onMessageReady(int clientId, EInternalEvent event)
{
    EarlyLogI("MessageReceiver::onMessageReady: Received message [%d] from [%d]",
              static_cast<uint8_t>(event), clientId);

    if (event == EInternalEvent::BootDaemonSubscribed) {
        mSubscriptionManager.onSubscribe(clientId, event);
    }

    mEventReceiver.onEventReceived(event);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
