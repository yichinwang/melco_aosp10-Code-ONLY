/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "SocketServer.h"

#include <VehicleInfoDaemonLog.h>

#include <MessageType.h>
#include <functional>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SocketServer::SocketServer(const std::string& socketName, IMessageReceiver& messageReceiver)
    : mMessageReceiver{messageReceiver}
    , mDisconnectListener{nullptr}
    , mServerSocket{socketName, std::bind(&SocketServer::onStart, this),
                    std::bind(&SocketServer::onStop, this)}
{
}

void SocketServer::registerDisconnectHandler(IDisconnectListener* const listener)
{
    if (mDisconnectListener == nullptr) {
        if (listener != nullptr) {
            mDisconnectListener = listener;
        }
    }
}

void SocketServer::start()
{
    using std::placeholders::_1;
    const bool startResult =
        mServerSocket.start(std::bind(&SocketServer::onNewConnection, this, _1),
                            std::bind(&SocketServer::onConnectionClosed, this, _1),
                            std::bind(&SocketServer::onReadyRead, this, _1));
    if (!startResult) {
        MLOGW(LogFuncId::VID, LogId::SocketServer_start_Failed_to_start);
    }
}

void SocketServer::stop() { mServerSocket.stop(); }

void SocketServer::send(int clientId, const std::vector<u_int8_t>& data)
{
    auto it = mClients.find(clientId);
    if (it != mClients.end()) {
        auto& clientSocket = it->second;
        if (clientSocket->write(data) == 0) {
            MLOGW(LogFuncId::VID, LogId::SocketServer_send_Error_writing_to_socket, clientId);
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::SocketServer_send_Attempt_to_send_to_nonexistent_client,
              clientId);
    }
}

void SocketServer::onStart() {}
void SocketServer::onStop() {}

void SocketServer::onNewConnection(std::shared_ptr<Socket> socket)
{
    int socketFd = socket->getFileDescriptor();

    MLOGI(LogFuncId::VID, LogId::SocketServer_onNewConnection, socketFd);

    if (!mClients.insert(std::make_pair(socketFd, socket)).second) {
        MLOGW(LogFuncId::VID, LogId::SocketServer_onNewConnection_Already_registered, socketFd);
    }
}

void SocketServer::onConnectionClosed(const std::shared_ptr<Socket> socket)
{
    int socketFd = socket->getFileDescriptor();

    MLOGI(LogFuncId::VID, LogId::SocketServer_onConnectionClosed, socketFd);

    if (mClients.erase(socketFd) > 0) {
        if (mDisconnectListener != nullptr) {
            mDisconnectListener->onDisconnect(socketFd);
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::SocketServer_onConnectionClosed_Attempt_to_remove_nonexistent,
              socketFd);
    }
}

void SocketServer::onReadyRead(const std::shared_ptr<Socket> socket)
{
    auto messages = mParser.parse(socket->readAll());
    if (!messages.empty()) {
        for (const auto& message : messages) {
            mMessageReceiver.onMessageReady(socket->getFileDescriptor(), message.type(),
                                            message.data());
        }
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
