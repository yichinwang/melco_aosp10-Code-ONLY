/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestSender.h"
#include "IRequestSender.h"
#include <GetRequest.h>
#include <Message.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

GetRequestSender::GetRequestSender(IRequestSender& requestSender)
    : mRequestSender{requestSender}
{
}

void GetRequestSender::send(int requestId, const std::string& key, ParamType parType)
{
    GetRequest request;
    request.mKey = key;
    request.mRequestId = requestId;
    request.mType = parType;

    auto rawRequest = serialize(request);
    Message<MessageType> message{MessageType::GET_REQUEST, rawRequest};
    mRequestSender.send(message.serialize());
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
