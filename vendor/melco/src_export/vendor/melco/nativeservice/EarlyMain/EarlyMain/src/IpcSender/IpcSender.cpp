/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IpcSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

IpcSender::IpcSender(IRawMessageSender& rawMessageSender, IClientIdProvider& clientIdProvider)
    : mEarlyCameraNotificationSender{rawMessageSender, clientIdProvider}
    , mBootDaemonNotificationSender{rawMessageSender, clientIdProvider}
{
}

IEarlyCameraNotificationSender& IpcSender::getEarlyCameraNotificationSender()
{
    return mEarlyCameraNotificationSender;
}

IBootDaemonNotificationSender& IpcSender::getBootDaemonNotificationSender()
{
    return mBootDaemonNotificationSender;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
