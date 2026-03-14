/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonClient.h"
#include "Constants.h"
#include "IBootDaemonListener.h"
#include "LogConstants.h"
#include <EInternalEvent.h>

#include <functional>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

BootDaemonClient::BootDaemonClient(const std::weak_ptr<IBootDaemonListener> listener)
    : mIpcSender{mSocket}
    , mImpl{listener}
    , mSocketClient{mSocket, mImpl}
{
    mSocket.connect(SOCKET_NAME);
    mSocketClient.start();
    mIpcSender.send(EInternalEvent::BootDaemonSubscribed);
}

void BootDaemonClient::disconnect() { mSocketClient.stop(); }

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
