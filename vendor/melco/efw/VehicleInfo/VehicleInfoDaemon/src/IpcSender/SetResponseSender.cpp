/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseSender.h"
#include <Message.h>
#include <MessageType.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

SetResponseSender::SetResponseSender(IRawMessageSender& rawMessageSender)
    : mRawMessageSender{rawMessageSender}
{
}

void SetResponseSender::sendResponse(int clientId, const SetResponse& response)
{
    auto rawResponse = common::serialize(response);
    Message<MessageType> message{MessageType::SET_RESPONSE, rawResponse};
    mRawMessageSender.send(clientId, message.serialize());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
