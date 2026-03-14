/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraClient.h"

#include <Consts.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

const std::chrono::milliseconds kConnectRetryTimeout(10000);

EarlyCameraClient::EarlyCameraClient(const std::weak_ptr<IEarlyCameraListener> listener)
    : mSocket(kConnectRetryTimeout)
    , mIpcSender{mSocket}
    , mImpl{listener, mIpcSender}
    , mSocketClient{mSocket, mImpl, std::bind(&EarlyCameraClient::onConnectionLost, this)}
{
    mSocket.connect(common::SOCKET_NAME);
    mSocketClient.start();
    mIpcSender.send(common::InEarlyMainEvent::earlyCameraSubscribed);
}

void EarlyCameraClient::earlyCameraReady() { mImpl.earlyCameraReady(); }

void EarlyCameraClient::earlyCameraFinished() { mImpl.earlyCameraFinished(); }

void EarlyCameraClient::onConnectionLost()
{
    mSocket.disconnect();
    mSocket.connect(common::SOCKET_NAME);
    mIpcSender.send(common::InEarlyMainEvent::earlyCameraSubscribed);
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
