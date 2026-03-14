/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDaemonNotificationSender.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

CameraDaemonNotificationSender::CameraDaemonNotificationSender(IRawMessageSender& rawMessageSender,
                                                               IClientIdProvider& clientIdProvider)
    : mRawMessageSender{rawMessageSender}
    , mClientIdProvider{clientIdProvider}
{
}

void CameraDaemonNotificationSender::switchCameraRole()
{
    sendEvent(common::OutBootdEvent::switchCameraRole);
}

void CameraDaemonNotificationSender::switchRoleOfTouchControl()
{
    sendEvent(common::OutBootdEvent::switchRoleOfTouchControl);
}

void CameraDaemonNotificationSender::sendEvent(common::OutBootdEvent event)
{
    MLOGI(LogFuncId::BOOTD, LogId::CameraDaemonNotificationSender_sendEvent,
          common::outBootdEventToStr(event));

    mRawMessageSender.send(mClientIdProvider.getClientId(ClientType::CameraDaemon), event);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
