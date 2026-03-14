/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHmiClient.h"

#include "ISocketClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using common::InBootdEvent;

EarlyHmiClient::EarlyHmiClient(std::unique_ptr<ISocketClient> socketClient,
                               std::weak_ptr<IEarlyHmiListener> listener)
    : mSocketClient{std::move(socketClient)}
    , mImpl{listener}
{
    mSocketClient->setDisconnectListener(std::bind(&EarlyHmiClient::onConnectionLost, this));
    mSocketClient->setReceiver(mImpl);

    mSocketClient->start();
    mSocketClient->send(common::InBootdEvent::earlyHmiSubscribed);
}

void EarlyHmiClient::notifyEarlyHmiReady()
{
    mSocketClient->send(InBootdEvent::notifyEarlyHmiReady);
}

void EarlyHmiClient::disclaimerIsReadyToEnd()
{
    mSocketClient->send(InBootdEvent::disclaimerReadyToEnd);
}

void EarlyHmiClient::splashScreenDisplayEnd()
{
    mSocketClient->send(InBootdEvent::splashscreenReadyToEnd);
}

void EarlyHmiClient::shutdownScreenDisplayEnd()
{
    mSocketClient->send(InBootdEvent::shutdownScreenDisplayEnd);
}

void EarlyHmiClient::onConnectionLost()
{
    mSocketClient->send(common::InBootdEvent::earlyHmiSubscribed);
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
