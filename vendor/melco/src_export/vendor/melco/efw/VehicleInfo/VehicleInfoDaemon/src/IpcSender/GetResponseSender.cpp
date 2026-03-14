/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetResponseSender.h"
#include <Message.h>
#include <MessageType.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

GetResponseSender::GetResponseSender(IRawMessageSender& rawMessageSender)
    : mRawMessageSender{rawMessageSender}
{
}

void GetResponseSender::sendGetResponse(int clientId, const GetResponse& gr)
{
    auto rawResponse = serialize(gr);
    Message<MessageType> message{MessageType::GET_RESPONSE, rawResponse};
    mRawMessageSender.send(clientId, message.serialize());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
