/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "common/ServerSocket.h"
#include "LogdogExLoggerReceiver.h"
#include "LogdogExLoggerDeclaration.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "Receiver"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

LogdogExLoggerReceiver::LogdogExLoggerReceiver(
        const std::string socketName,
        LogdogExLoggerStateCallback& callback)
    : m_serverSocket(new ServerSocket(socketName, *this))
    , m_clientSocket(nullptr)
    , m_callback(callback)
{
}

LogdogExLoggerReceiver::~LogdogExLoggerReceiver()
{
}

void LogdogExLoggerReceiver::start()
{
    m_serverSocket->start();
}

void LogdogExLoggerReceiver::stop()
{
    m_serverSocket->stop();
}

void LogdogExLoggerReceiver::onNewConnection(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "%s client connected", m_serverSocket->getSocketName().c_str());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_RECEIVER_ON_NEW_CONNECTION, {m_serverSocket->getSocketName()}, {16});

    m_clientSocket = sock;
    m_callback.setClientSocket(m_clientSocket);
     
    m_callback.onConnectionStateChange();
}

void LogdogExLoggerReceiver::onCloseConnection(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "%s client disconnected", m_serverSocket->getSocketName().c_str());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_RECEIVER_ON_CLOSE_CONNECTION, {m_serverSocket->getSocketName()}, {16});

    m_clientSocket.reset(new Socket());
    m_callback.setClientSocket(m_clientSocket);
}

void LogdogExLoggerReceiver::onReadyRead(std::shared_ptr<Socket> sock)
{
    // NOP
}

void LogdogExLoggerReceiver::onQueueMessage()
{
    // NOP
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
