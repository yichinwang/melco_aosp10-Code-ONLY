/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonNotificationSender.h"

#include <LogConstants.h>
#include <Message.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

BootDaemonNotificationSender::BootDaemonNotificationSender(IRawMessageSender& rawMessageSender,
                                                           IClientIdProvider& clientIdProvider)
    : mRawMessageSender{rawMessageSender}
    , mClientIdProvider{clientIdProvider}
{
}

void BootDaemonNotificationSender::cameraOn() { sendEvent(base::EOutEventMessage::CameraStatusOn); }

void BootDaemonNotificationSender::cameraOff()
{
    sendEvent(base::EOutEventMessage::CameraStatusOff);
};

void BootDaemonNotificationSender::sendEvent(base::EOutEventMessage event)
{
    using com::mitsubishielectric::ahu::common::Message;
    Message<base::EOutEventMessage> msgToSend{event};

    EarlyLogI("BootDaemonNotificationSender: sending event [%u] to BootDaemon",
              static_cast<uint8_t>(event));

    mRawMessageSender.send(mClientIdProvider.getClientId(ClientType::BootDaemon),
                           msgToSend.serialize());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
