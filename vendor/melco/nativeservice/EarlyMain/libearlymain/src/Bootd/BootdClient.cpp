/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdClient.h"

#include <Consts.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

BootdClient::BootdClient(const std::weak_ptr<IBootdListener> listener)
    : mIpcSender{mSocket}
    , mImpl{listener, mIpcSender}
    , mSocketClient{mSocket, mImpl, std::bind(&BootdClient::onConnectionLost, this)}
{
    mSocket.connect(common::SOCKET_NAME);
    mSocketClient.start();
    mIpcSender.send(common::InEarlyMainEvent::bootDaemonSubscribed);
}

void BootdClient::bootDaemonReady() { mImpl.bootDaemonReady(); }
void BootdClient::terminationRequest() { mImpl.terminationRequest(); }

void BootdClient::disconnect() { mSocketClient.stop(); }

void BootdClient::onConnectionLost()
{
    mSocket.disconnect();
    mSocket.connect(common::SOCKET_NAME);
    mIpcSender.send(common::InEarlyMainEvent::bootDaemonSubscribed);
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
