/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <unistd.h>
#include <sys/un.h>
#include <sys/socket.h>
#include <cutils/sockets.h>

#include <stdexcept>

#include "common/ServerSocket.h"
#include "LogdogExLoggerReceiver.h"
#include "LogdogExLoggerSnapshotLogReceiver.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "SnapshotLogReceiver"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

LogdogExLoggerSnapshotLogReceiver::LogdogExLoggerSnapshotLogReceiver(int port)
    : LogdogExLoggerReceiver(LOGDOG_EXLOGGER_SOCKETNAME_SNAPSHOTLOG, m_callback)
    , m_sender(new LogdogExLoggerSnapshotLogSender(port, m_callback))
    , m_data(nullptr)
    , m_readBytes(0)
    , m_bodyLength(0)
{
}

LogdogExLoggerSnapshotLogReceiver::~LogdogExLoggerSnapshotLogReceiver()
{
}

void LogdogExLoggerSnapshotLogReceiver::start()
{
    LogdogExLoggerReceiver::start();
    m_sender->start();
}

void LogdogExLoggerSnapshotLogReceiver::stop()
{
    LogdogExLoggerReceiver::stop();
    m_sender->stop();
}

void LogdogExLoggerSnapshotLogReceiver::clear()
{
    delete[] m_data;
    m_readBytes = 0;
    m_bodyLength = 0;
}

void LogdogExLoggerSnapshotLogReceiver::onCloseConnection(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "%s client disconnected", m_serverSocket->getSocketName().c_str());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SNAPSHOTLOG_RECEIVER_ON_CLOSE_CONNECTION, {m_serverSocket->getSocketName()}, {16});

    LogdogExLoggerReceiver::onCloseConnection(sock);
    clear();
}

void LogdogExLoggerSnapshotLogReceiver::onReadyRead(std::shared_ptr<Socket> sock)
{
    bool isClear = false;
    int32_t totalLen = 0;
    int ret = 0;

    
    if (m_bodyLength == 0)
    {
        ret = sock->readInt(&totalLen);
        if (ret < static_cast<int>(sizeof(totalLen)))
        {
            
            LDD_LOGD(LOG_CLASSNAME, "client readInt error. (ret:%d)", ret);
        }
        else
        {
            if (totalLen <= 0)
            {
                
                LDD_LOGE(LOG_CLASSNAME, "totalLen(%d) error", totalLen);
                LogdogExLoggerCyclicLog::LogOutW(LOGID_SNAPSHOTLOG_RECEIVER_READ_ERROR_TOTALLEN, {ret, totalLen});

                m_callback.onSendComplete(LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_OTHER_ERROR);
            }
            else
            {
                m_bodyLength = totalLen - sizeof(totalLen);
                if (m_bodyLength < sizeof(int32_t))
                {
                    LDD_LOGE(LOG_CLASSNAME, "m_bodyLength(%d) error", m_bodyLength);
                    m_callback.onSendComplete(LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_OTHER_ERROR);
                }
                else
                {
                m_data = new uint8_t[m_bodyLength];
                m_readBytes = 0;
                }
            }
        }
    }

    
    if (0 < m_bodyLength)
    {
        int ret = sock->read(m_data + m_readBytes, m_bodyLength - m_readBytes);
        if (ret <= 0)
        {
            
            LDD_LOGE(LOG_CLASSNAME, "data read error. ret(%d) errno(%d)", ret, errno);
            LogdogExLoggerCyclicLog::LogOutW(LOGID_SNAPSHOTLOG_RECEIVER_READ_ERROR, {ret, errno});

            m_callback.onSendComplete(LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_OTHER_ERROR);
            isClear = true;
        }
        else
        {
            m_readBytes += ret;
            LDD_LOGD(LOG_CLASSNAME, "data readBbytes(%d) bodyLen(%d)", m_readBytes, m_bodyLength);

            if (m_bodyLength <= m_readBytes)
            {
                LDD_LOGD(LOG_CLASSNAME, "read complete. readBytes(%d) bodyLen(%d)", m_readBytes, m_bodyLength);
                
                if (m_data != nullptr)
                {
                    onRecvComplete((uint8_t*)m_data);
                }
                isClear = true;
            }
        }
    }

    if (isClear)
    {
        clear();
    }
}

void LogdogExLoggerSnapshotLogReceiver::onRecvComplete(uint8_t* data)
{
    LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT result = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_OTHER_ERROR;
    SenderMessage* msg = nullptr;

    
    msg = makeSenderMessage(data);
    if (msg)
    {
        
        bool ret = m_sender->pushRequest(msg);
        if (ret)
        {
            result = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS;
        }
        else
        {
            result = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_DISCONNECTED;
        }
    }

    LogdogExLoggerCyclicLog::LogOutI(LOGID_SNAPSHOTLOG_RECEIVER_ON_RECV_COMPLATE, {result});

    if (result != LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS)
    {
        m_callback.onSendComplete(result);
        delete msg;
    }
}

SenderMessage* LogdogExLoggerSnapshotLogReceiver::makeSenderMessage(uint8_t* data)
{
    SenderMessage* msg = nullptr;
    uint8_t* p = data;
    uint8_t  filename[128] = {0};
    int32_t  filenameLen = 0;
    int32_t  logdataLen = 0;

    
    memcpy(&filenameLen, p, sizeof(filenameLen));
    p += sizeof(filenameLen);
    if (filenameLen <= 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "filename length(%d) error", filenameLen);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_SNAPSHOTLOG_RECEIVER_FILENAME_LEN_ERROR, {filenameLen});
    }
    else
    {
        
        memcpy(filename, p, filenameLen);
        filename[filenameLen] = '\0';
        p += filenameLen;

        
        std::string filenameStr(reinterpret_cast<const char*>(filename));
        LDD_LOGD(LOG_CLASSNAME, "filenameLen(%d) filename(%s)", filenameLen, filenameStr.c_str());

        
        memcpy(&logdataLen, p, sizeof(logdataLen));
        p += sizeof(logdataLen);
        if (logdataLen <= 0)
        {
            LDD_LOGE(LOG_CLASSNAME, "log data length(%d) error", logdataLen);
            LogdogExLoggerCyclicLog::LogOutW(LOGID_SNAPSHOTLOG_RECEIVER_LOGDATA_LEN_ERROR, {logdataLen});
        }
        else
        {
            LDD_LOGD(LOG_CLASSNAME, "logdataLen(%d)", logdataLen);

            
            std::string startSeparator = "[Cmp_" + filenameStr + "_FileStart]";
            std::string endSeparator   = "[Cmp_" + filenameStr + "_FileEnd]";
            int32_t  newdataLen = startSeparator.size() + logdataLen + endSeparator.size();
            uint8_t* newdata = new uint8_t[newdataLen];
            uint8_t* pp = newdata;
            memcpy(pp, startSeparator.c_str(), startSeparator.size());
            pp += startSeparator.size();
            memcpy(pp, p, logdataLen);
            pp += logdataLen;
            memcpy(pp, endSeparator.c_str(), endSeparator.size());

            LogdogExLoggerCyclicLog::LogOutI(LOGID_SNAPSHOTLOG_RECEIVER_SNAPSHOTLOG, {logdataLen}, {40}, {filenameStr});

            
            msg = new SenderMessage(newdata, newdataLen);
        }
    }

    return msg;
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
