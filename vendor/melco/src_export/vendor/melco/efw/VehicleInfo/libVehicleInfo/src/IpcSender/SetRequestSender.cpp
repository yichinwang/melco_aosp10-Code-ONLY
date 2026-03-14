/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequestSender.h"
#include "IRequestSender.h"
#include <Message.h>
#include <SetRequest.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

SetRequestSender::SetRequestSender(IRequestSender& requestSender)
    : mRequestSender{requestSender}
{
}

void SetRequestSender::send(int requestId,
                            const std::string& key,
                            const std::vector<uint8_t>& data,
                            common::ParamType paramType)
{
    SetRequest request;
    request.mKey = key;
    request.mRequestId = requestId;
    request.mValue = data;
    request.mType = paramType;

    auto rawRequest = serialize(request);
    Message<MessageType> message{MessageType::SET_REQUEST, rawRequest};
    mRequestSender.send(message.serialize());
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
