/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotificationSender.h"
#include <Message.h>
#include <MessageType.h>

using com::mitsubishielectric::ahu::common::Message;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

NotificationSender::NotificationSender(IRawMessageSender& rawMessageSender)
    : mRawMessageSender{rawMessageSender}
{
}

void NotificationSender::sendNotification(int clientId, const CyclicNotification& cn)
{
    auto rawNotification = serialize(cn);
    Message<MessageType> message{MessageType::NOTIFY_CHANGES, rawNotification};
    mRawMessageSender.send(clientId, message.serialize());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com