/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogExLoggerSerialLogSender.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "SerialLogSender"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

const int kTimeStampLength = 16;

LogdogExLoggerSerialLogSender::LogdogExLoggerSerialLogSender(int port, ILogdogExLoggerStateCallback& callback)
    : LogdogExLoggerSender(port, *this, callback)
{
}

LogdogExLoggerSerialLogSender::~LogdogExLoggerSerialLogSender()
{
}

void LogdogExLoggerSerialLogSender::onNewConnection(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "client connected - sock:%d", sock->getFileDescriptor());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SERIALLOG_SENDER_ON_NEW_CONNECTION);

    LogdogExLoggerSender::onNewConnection(sock);

    
    SenderMessage* msg = makeSerialLogStartMessage();
    pushRequest(msg);
}

SenderMessage* LogdogExLoggerSerialLogSender::makeSerialLogStartMessage()
{
    char cTimeString[kTimeStampLength];
    struct timespec ts;
    struct tm time;

    
    clock_gettime(CLOCK_REALTIME, &ts);
    localtime_r(&ts.tv_sec, &time);

    
    snprintf(cTimeString, kTimeStampLength, "%04d%02d%02d%02d%02d%02d",
    time.tm_year + 1900, time.tm_mon + 1, time.tm_mday, time.tm_hour, time.tm_min, time.tm_sec);
    std::string message = "<<<[SerialLogStart:" + std::string(cTimeString) + "]>>>" + "\n";

    

    
    int len = message.size();
    uint8_t* buffer = new uint8_t[len];
    memcpy(buffer, message.c_str(), len);

    
    SenderMessage* msg = new SenderMessage(buffer, len);
    return msg;
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
