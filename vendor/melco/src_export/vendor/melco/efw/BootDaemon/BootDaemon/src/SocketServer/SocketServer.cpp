/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SocketServer.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SocketServer::SocketServer(IMessageReceiver& messageReceiver,
                           IDisconnectListener& listener,
                           IMessageServer& messageServer)
    : mMessageReceiver{messageReceiver}
    , mDisconnectListener{listener}
    , mMessageServer{messageServer}
{
}

SocketServer::~SocketServer() { stop(); }

void SocketServer::start()
{
    using namespace std::placeholders;
    mMessageServer.initialize(std::bind(&SocketServer::onNewConnection, this, _1),
                              std::bind(&SocketServer::onConnectionClosed, this, _1));

    mMessageServer.setMessageHandler(std::bind(&SocketServer::onReadyRead, this, _1, _2));

    mMessageServer.start();
}

void SocketServer::stop() { mMessageServer.stop(); }

void SocketServer::send(ClientId clientId, common::OutBootdEvent outEvent)
{
    mMessageServer.sendMessage(clientId, outEvent);
}

void SocketServer::onNewConnection(ClientId clientId)
{
    MLOGI(LogFuncId::BOOTD, LogId::SocketServer_onNewConnection, clientId.toString().c_str());
}

void SocketServer::onConnectionClosed(ClientId clientId)
{
    MLOGI(LogFuncId::BOOTD, LogId::SocketServer_onConnectionClosed, clientId.toString().c_str());

    mDisconnectListener.onDisconnect(clientId);
}

void SocketServer::onReadyRead(ClientId clientId, common::InBootdEvent inEvent)
{
    mMessageReceiver.onMessageReady(clientId, inEvent);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
