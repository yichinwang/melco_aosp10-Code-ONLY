/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscribeRequestReceiver.h"
#include <SubscriptionRequest.h>

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

SubscribeRequestReceiver::SubscribeRequestReceiver(ISubscriptionControl& subscriptionControl)
    : mSubscriptionControl{subscriptionControl}
{
}

void SubscribeRequestReceiver::onReceive(int clientId,
                                         common::MessageType type,
                                         const std::vector<uint8_t>& data)
{
    SubscriptionRequest sr;

    switch (type) {
    case MessageType::SUBSCRIBE_REQUEST:
        deserialize(data, sr);
        mSubscriptionControl.subscribe(clientId, sr);
        break;
    case MessageType::UNSUBSCRIBE_REQUEST:
        deserialize(data, sr);
        mSubscriptionControl.unsubscribe(clientId, sr);
        break;
    default:
        MLOGW(LogFuncId::VID, LogId::SubscribeRequestReceiver_onReceive_Wrong_message_type,
              static_cast<uint8_t>(type));
        break;
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
