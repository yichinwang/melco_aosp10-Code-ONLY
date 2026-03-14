/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionResponseSender.h"
#include <Message.h>
#include <Pack.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

SubscriptionResponseSender::SubscriptionResponseSender(IRawMessageSender& rawMessageSender)
    : mRawMessageSender{rawMessageSender}
{
}

void SubscriptionResponseSender::sendSubscribeResponse(int clientId, const SubscriptionResponse& sr)
{
    sendSubscriptionResponse(clientId, MessageType::SUBSCRIBE_RESPONSE, sr);
}

void SubscriptionResponseSender::sendUnsubscribeResponse(int clientId,
                                                         const SubscriptionResponse& sr)
{
    sendSubscriptionResponse(clientId, MessageType::UNSUBSCRIBE_RESPONSE, sr);
}

void SubscriptionResponseSender::sendSubscriptionResponse(int clientId,
                                                          MessageType mt,
                                                          const SubscriptionResponse& sr)
{
    auto rawResponse = serialize(sr);
    Message<MessageType> message{mt, rawResponse};
    mRawMessageSender.send(clientId, message.serialize());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com