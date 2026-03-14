/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionRequestSender.h"
#include "IRequestSender.h"
#include <Message.h>
#include <SubscriptionRequest.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

SubscriptionRequestSender::SubscriptionRequestSender(IRequestSender& requestSender)
    : mRequestSender{requestSender}
{
}

void SubscriptionRequestSender::sendSubscribe(int requestId,
                                              const std::string& key,
                                              common::ParamType paramType)
{
    sendSubscribeRequest(requestId, MessageType::SUBSCRIBE_REQUEST, key, paramType);
}

void SubscriptionRequestSender::sendUnsubscribe(int requestId,
                                                const std::string& key,
                                                common::ParamType paramType)
{
    sendSubscribeRequest(requestId, MessageType::UNSUBSCRIBE_REQUEST, key, paramType);
}

void SubscriptionRequestSender::sendSubscribeRequest(int requestId,
                                                     MessageType mt,
                                                     const std::string& key,
                                                     ParamType paramType)
{
    SubscriptionRequest request;
    request.mKey = key;
    request.mRequestId = requestId;
    request.mType = paramType;

    auto rawRequest = serialize(request);
    Message<MessageType> message{mt, rawRequest};
    mRequestSender.send(message.serialize());
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com