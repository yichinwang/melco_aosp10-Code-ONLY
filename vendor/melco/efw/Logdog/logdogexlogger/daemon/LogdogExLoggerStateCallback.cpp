/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <vector>

#include "common/Socket.h"
#include "LogdogExLoggerStateCallback.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "StateCallback"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

LogdogExLoggerStateCallback::LogdogExLoggerStateCallback()
    : m_status(LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_DISCONNECTED)
{
}

LogdogExLoggerStateCallback::~LogdogExLoggerStateCallback()
{
}

void LogdogExLoggerStateCallback::setClientSocket(const std::shared_ptr<Socket> sock)
{
    const std::lock_guard<std::mutex> lock(m_mutex);
    m_clientSocket = sock;
}

void LogdogExLoggerStateCallback::onConnectionStateChange()
{
    if (std::shared_ptr<Socket> sock = m_clientSocket.lock()) {
        LDD_LOGD(LOG_CLASSNAME, "onConnectionStateChange state:0x%02x valid:%d",
            m_status, sock->valid());
        LogdogExLoggerCyclicLog::LogOutI(LOGID_STATE_CALLBACK_ON_CONNECTION_STATE_CHANGE,
            {m_status, sock->valid()});

        std::lock_guard<std::mutex> lock(m_mutex);
        if (sock->valid())
        {
            const std::vector<uint8_t> data = {m_status};
            sock->write(data);
        }
    }
}

void LogdogExLoggerStateCallback::onConnectionStateChange(const LOGDOG_EXLOGGER_NOTIFY_MSG_STATE status)
{
    m_status = status;
    onConnectionStateChange();
}

void LogdogExLoggerStateCallback::onSendComplete(const LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT result)
{
    if (std::shared_ptr<Socket> sock = m_clientSocket.lock()) {
        LDD_LOGD(LOG_CLASSNAME, "onSendComplete state:0x%02x valid:%d", result, sock->valid());
        LogdogExLoggerCyclicLog::LogOutI(LOGID_STATE_CALLBACK_ON_SEND_COMPLETE,
            {result, sock->valid()});

        std::lock_guard<std::mutex> lock(m_mutex);
        if (sock->valid())
        {
            const std::vector<uint8_t> data = {result};
            sock->write(data);
        }
    }
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric

