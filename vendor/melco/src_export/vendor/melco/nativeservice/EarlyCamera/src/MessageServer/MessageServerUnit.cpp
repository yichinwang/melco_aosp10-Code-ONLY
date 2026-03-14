/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/MessageServerUnit.h"
#include "Base/Constants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

MessageServerUnit::MessageServerUnit(std::unique_ptr<IInternalEventPusher> internalEventPusher)
    : mBootDaemonEventReceiver{std::move(internalEventPusher)}
    , mMessageReceiver{mBootDaemonEventReceiver, mSubscriptionManager}
    , mServerSocket{SOCKET_NAME}
    , mMessageServer{mServerSocket, mMessageReceiver}
    , mBootDaemonNotificationSender{mMessageServer, mSubscriptionManager}
    , mCameraStatusNotifier{mBootDaemonNotificationSender}
{
}

void MessageServerUnit::start() { mMessageServer.start(); }

void MessageServerUnit::stop() { mMessageServer.stop(); }

IInternalEventListener& MessageServerUnit::getCameraStatusNotifier()
{
    return mCameraStatusNotifier;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
