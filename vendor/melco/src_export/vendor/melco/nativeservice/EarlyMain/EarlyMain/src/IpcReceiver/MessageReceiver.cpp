/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"

#include <ClientType.h>
#include <EarlyLog.h>
#include <LogConstants.h>

#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

MessageReceiver::MessageReceiver(IEventReceiver& eventReceiver,
                                 ISubscriptionManager& subscriptionManager)
    : mEventReceiver{eventReceiver}
    , mSubscriptionManager{subscriptionManager}
{
}

void MessageReceiver::onMessageReady(int clientId,
                                     common::InEarlyMainEvent event,
                                     const std::vector<uint8_t>&)
{
    common::EarlyLogI(EARLYMAIN_TAG,
                      "MessageReceiver::onMessageReady: Received message '%d' from '%d'",
                      static_cast<int>(event), clientId);

    using common::InEarlyMainEvent;
    if (event == InEarlyMainEvent::earlyCameraSubscribed ||
        event == InEarlyMainEvent::bootDaemonSubscribed) {
        mSubscriptionManager.onSubscribe(clientId, event);
    }

    mEventReceiver.onEventReceived(event);

    const std::string clientName = clientTypeToStr(mSubscriptionManager.getClientType(clientId));

    common::EarlyLogI(EARLYMAIN_TAG, "EARLYMAIN_EVENT[%s->EMAIN]: received %s", clientName.c_str(),
                      common::inEarlyMainEventToStr(event));
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
