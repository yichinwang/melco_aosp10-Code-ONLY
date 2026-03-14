/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDaemonClient.h"

#include "ISocketClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using common::InBootdEvent;

CameraDaemonClient::CameraDaemonClient(std::unique_ptr<ISocketClient> socketClient,
                                       std::weak_ptr<ICameraDaemonListener> listener)
    : mSocketClient{std::move(socketClient)}
    , mImpl{listener}
{
    mSocketClient->setDisconnectListener(std::bind(&CameraDaemonClient::onConnectionLost, this));
    mSocketClient->setReceiver(mImpl);

    mSocketClient->start();
    mSocketClient->send(common::InBootdEvent::cameraDaemonSubscribed);
}

void CameraDaemonClient::cameraReady() { mSocketClient->send(InBootdEvent::cameraReady); }

void CameraDaemonClient::rvcDisplayCompleted()
{
    mSocketClient->send(InBootdEvent::rvcDisplayCompleted);
}

void CameraDaemonClient::rvcCancelation() { mSocketClient->send(InBootdEvent::rvcCancelation); }

void CameraDaemonClient::onConnectionLost()
{
    mSocketClient->send(common::InBootdEvent::cameraDaemonSubscribed);
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
