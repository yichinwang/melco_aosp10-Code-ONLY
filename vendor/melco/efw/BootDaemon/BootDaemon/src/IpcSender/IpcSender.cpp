/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IpcSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

IpcSender::IpcSender(IRawMessageSender& rawMessageSender,
                     IClientIdProvider& clientIdProvider,
                     IVpdNotificationSender& vpdNotificationSender)
    : mEarlyNotificationSender{rawMessageSender, clientIdProvider}
    , mCameraDaemonNotificationSender{rawMessageSender, clientIdProvider}
    , mVpdNotificationSenderWrapper(vpdNotificationSender)
{
}

IEarlyHmiNotificationSender& IpcSender::getEarlyHmiNotificationSender()
{
    return mEarlyNotificationSender;
}

ICameraDaemonNotificationSender& IpcSender::getCameraDaemonNotificationSender()
{
    return mCameraDaemonNotificationSender;
}

IVpdNotificationSenderWrapper& IpcSender::getVpdNotificationSenderWrapper()
{
    return mVpdNotificationSenderWrapper;
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
