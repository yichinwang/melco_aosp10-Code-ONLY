/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainSocketServer.h"

#include "IDisconnectListener.h"
#include "IMessageReceiver.h"
#include "IMessageServer.h"

#include <EarlyLog.h>
#include <LogConstants.h>

#include <functional>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMainSocketServer::EarlyMainSocketServer(IMessageServer& messageServer,
                                             IMessageReceiver& messageReceiver,
                                             IDisconnectListener& disconnectListener)
    : mMessageServer{messageServer}
    , mMessageReceiver{messageReceiver}
    , mDisconnectListener{disconnectListener}
{
}

void EarlyMainSocketServer::start()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMainSocketServer::start()");
    mMessageServer.init(
        std::bind(&EarlyMainSocketServer::onReadyRead, this, std::placeholders::_1,
                  std::placeholders::_2, std::placeholders::_3),
        std::bind(&EarlyMainSocketServer::onConnect, this, std::placeholders::_1),
        std::bind(&EarlyMainSocketServer::onDisconnect, this, std::placeholders::_1));
    mMessageServer.start();
}

void EarlyMainSocketServer::stop()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMainSocketServer::stop()");
    mMessageServer.stop();
}

void EarlyMainSocketServer::onDisconnect(int clientId)
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMainSocketServer::onDisconnect(). ClientId: %d",
                      clientId);
    mDisconnectListener.onDisconnect(clientId);
}

void EarlyMainSocketServer::onConnect(int clientId)
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMainSocketServer::onConnect(). ClientId: %d", clientId);
}

void EarlyMainSocketServer::onReadyRead(int clientId,
                                        common::InEarlyMainEvent event,
                                        const std::vector<uint8_t>& data)
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMainSocketServer::onMessageReady().ClientId: %d",
                      clientId);
    mMessageReceiver.onMessageReady(clientId, event, data);
}

void EarlyMainSocketServer::send(int clientId, const std::vector<uint8_t>& data)
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMainSocketServer::send(). ClientId: %d", clientId);
    mMessageServer.sendMessage(clientId, data);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
