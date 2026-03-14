/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "MessageServer.h"

#include <EarlyLog.h>
#include <LogConstants.h>
#include <functional>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

MessageServer::MessageServer(ServerSocket& serverSocket, Executor& executor)
    : mServerSocket{serverSocket}
    , mExecutor{executor}
{
    mServerSocket.initialize(std::bind(&MessageServer::onStart, this),
                             std::bind(&MessageServer::onStop, this));
}

MessageServer::~MessageServer() { stop(); }

void MessageServer::start()
{
    using std::placeholders::_1;
    mExecutor.execute([this] {
        const bool startResult =
            mServerSocket.start(std::bind(&MessageServer::onNewConnection, this, _1),
                                std::bind(&MessageServer::onConnectionClosed, this, _1),
                                std::bind(&MessageServer::onReadyRead, this, _1));
        if (!startResult) {
            common::EarlyLogW(EARLYMAIN_TAG, "MessageServer::start: Failed to start");
        }
    });
}

void MessageServer::stop() { mServerSocket.stop(); }

void MessageServer::init(MessageHandler messageHandler,
                         ConnectionHandler connectionHandler,
                         DisconnectionHandler disconnectionHandler)
{
    mMessageHandler = std::move(messageHandler);
    mConnectionHandler = std::move(connectionHandler);
    mDisconnectionHandler = std::move(disconnectionHandler);
}

void MessageServer::sendMessage(int clientId, const std::vector<u_int8_t>& data)
{
    if (mClients.count(clientId)) {
        const auto clientSocket = mClients.at(clientId);
        if (!clientSocket->write(data)) {
            common::EarlyLogW(EARLYMAIN_TAG, "MessageServer::send: Error writing to socket '%d'",
                              clientId);
        }
    }
    else {
        common::EarlyLogW(EARLYMAIN_TAG,
                          "MessageServer::send: Attempt to send to nonexistent client '%d'",
                          clientId);
    }
}

void MessageServer::onStart() {}
void MessageServer::onStop() {}

void MessageServer::onNewConnection(std::shared_ptr<Socket> socket)
{
    int socketFd = socket->getFileDescriptor();

    common::EarlyLogI(EARLYMAIN_TAG, "MessageServer::onNewConnection: New client '%d'", socketFd);
    mConnectionHandler(socketFd);

    if (!mClients.insert(std::make_pair(socketFd, socket)).second) {
        common::EarlyLogW(EARLYMAIN_TAG, "MessageServer::onNewConnection: '%d' already registered",
                          socketFd);
    }
}

void MessageServer::onConnectionClosed(std::shared_ptr<Socket> socket)
{
    const int socketFd = socket->getFileDescriptor();

    common::EarlyLogI(EARLYMAIN_TAG, "MessageServer::onConnectionClosed: Client '%d' disconnected",
                      socketFd);

    if (mClients.erase(socketFd)) {
        mDisconnectionHandler(socketFd);
    }
    else {
        common::EarlyLogW(
            EARLYMAIN_TAG,
            "MessageServer::onConnectionClosed: Attempt to remove nonexistent client '%d'",
            socketFd);
    }
}

void MessageServer::onReadyRead(std::shared_ptr<Socket> socket)
{
    auto messages = mParser.parse(socket->readAll());
    if (!messages.empty()) {
        for (const auto& message : messages) {
            mMessageHandler(socket->getFileDescriptor(), message.type(), message.data());
        }
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
