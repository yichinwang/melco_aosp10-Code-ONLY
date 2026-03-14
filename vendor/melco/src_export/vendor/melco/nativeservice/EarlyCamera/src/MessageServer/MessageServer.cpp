/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "MessageServer/MessageServer.h"
#include <LogConstants.h>

#include <functional>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

MessageServer::MessageServer(lib::IEarlyCamServerSocket& serverSocket,
                             IMessageReceiver& messageReceiver)
    : mMessageReceiver{messageReceiver}
    , mServerSocket{serverSocket}
    , isStarted{false}
{
    mServerSocket.setStartCallback(std::bind(&MessageServer::onStart, this));
    mServerSocket.setStopCallback(std::bind(&MessageServer::onStop, this));
}

MessageServer::~MessageServer() { stop(); }

void MessageServer::start()
{
    using std::placeholders::_1;
    if (!isStarted) {
        isStarted = true;
        mThread = std::thread{[this] {
            bool startResult =
                mServerSocket.start(std::bind(&MessageServer::onNewConnection, this, _1),
                                    std::bind(&MessageServer::onConnectionClosed, this, _1),
                                    std::bind(&MessageServer::onReadyRead, this, _1));
            if (!startResult) {
                isStarted = false;
                EarlyLogW("MessageServer::start: Failed to start");
            }
        }};
    }
}

void MessageServer::stop()
{
    EarlyLogI("MessageServer::stop()");
    mServerSocket.stop();

    if (mThread.joinable()) {
        mThread.join();
    }
    isStarted = false;
}

void MessageServer::send(int clientId, const std::vector<u_int8_t>& data)
{
    std::lock_guard<std::mutex> lock(mMutex);
    EarlyLogW("MessageServer::send");
    if (mClients.count(clientId)) {
        auto clientSocket = mClients.at(clientId);
        EarlyLogW("MessageServer::send  - clientSocket->write() begin");
        if (!clientSocket->write(data)) {
            EarlyLogW("MessageServer::send: Error writing to socket [%d]", clientId);
        }
        EarlyLogW("MessageServer::send  - clientSocket->write() end");
    }
    else {
        EarlyLogW("MessageServer::send: Attempt to send to nonexistent client [%d]", clientId);
    }
}

void MessageServer::onStart() {}

void MessageServer::onStop() {}

void MessageServer::onNewConnection(std::shared_ptr<Socket> socket)
{
    std::lock_guard<std::mutex> lock(mMutex);
    int socketFd = socket->getFileDescriptor();

    EarlyLogI("MessageServer::onNewConnection: New client [%d]", socketFd);

    if (!mClients.insert(std::make_pair(socketFd, socket)).second) {
        EarlyLogW("MessageServer::onNewConnection: [%d] already registered", socketFd);
    }
}

void MessageServer::onConnectionClosed(std::shared_ptr<Socket> socket)
{
    std::lock_guard<std::mutex> lock(mMutex);
    int socketFd = socket->getFileDescriptor();

    EarlyLogI("MessageServer::onConnectionClosed: Client [%d] disconnected", socketFd);
    if (mClients.erase(socketFd)) {
        if (mDisconnectListener) {
            mDisconnectListener->onDisconnect(socketFd);
        }
    }
    else {
        EarlyLogW("MessageServer::onConnectionClosed: Attempt to remove nonexistent client [%d]",
                  socketFd);
    }
}

void MessageServer::onReadyRead(std::shared_ptr<Socket> socket)
{
    auto messages = mParser.parse(socket->readAll());
    if (!messages.empty()) {
        for (const auto& message : messages) {
            mMessageReceiver.onMessageReady(socket->getFileDescriptor(), message.type());
        }
    }
}

void MessageServer::registerDisconnectHandler(IDisconnectListener* listener)
{
    if (!mDisconnectListener) {
        if (listener) {
            mDisconnectListener = listener;
        }
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
