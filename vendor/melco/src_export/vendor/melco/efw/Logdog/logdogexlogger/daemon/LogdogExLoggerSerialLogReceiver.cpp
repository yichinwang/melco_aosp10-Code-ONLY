/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdexcept>

#include "common/ServerSocket.h"
#include "LogdogExLoggerReceiver.h"
#include "LogdogExLoggerSerialLogReceiver.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "SerialLogReceiver"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

LogdogExLoggerSerialLogReceiver::LogdogExLoggerSerialLogReceiver(int port)
    : LogdogExLoggerReceiver(LOGDOG_EXLOGGER_SOCKETNAME_SERIALLOG, m_callback)
    , m_sender(new LogdogExLoggerSerialLogSender(port, m_callback))
{
}

LogdogExLoggerSerialLogReceiver::~LogdogExLoggerSerialLogReceiver()
{
}

void LogdogExLoggerSerialLogReceiver::start()
{
    LogdogExLoggerReceiver::start();
    m_sender->start();
}

void LogdogExLoggerSerialLogReceiver::stop()
{
    LogdogExLoggerReceiver::stop();
    m_sender->stop();
}

void LogdogExLoggerSerialLogReceiver::onReadyRead(std::shared_ptr<Socket> sock)
{
    SenderMessage* msg = nullptr;

    auto data = sock->readAll();
    LDD_LOGD(LOG_CLASSNAME, "client read size: %lu", data.size());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SERIALLOG_RECEIVER_DATA, {static_cast<int>(data.size())});

    
    uint8_t* logdata = new uint8_t[data.size()];
    memcpy(logdata, data.data(), data.size());
    msg = new SenderMessage(logdata, data.size());

    
    if (!m_sender->pushRequest(msg))
    {
        delete msg;
    }
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
