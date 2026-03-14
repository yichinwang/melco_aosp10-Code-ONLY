/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <unistd.h>
#include <sys/un.h>
#include <sys/socket.h>
#include <cutils/sockets.h>
#include <poll.h>

#include "ExLoggerClientSocketThreadBase.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

ExLoggerClientSocketThreadBase::ExLoggerClientSocketThreadBase(const std::string& socketName)
 : ThreadBase("clientsocket"),
   m_socketName(socketName),
   m_socketd(INVALID_SOCKET),
   m_connected(false),
   m_externallogger_connected(false),
   m_sendResultTimeoutThread(nullptr)
{
    setSleepTime(1); 
}

ExLoggerClientSocketThreadBase::~ExLoggerClientSocketThreadBase()
{
}

void ExLoggerClientSocketThreadBase::setConnected(bool val)
{
    bool prevVal = m_connected;
    m_connected = val;
    if (prevVal != val)
    {
        notifyConnectedChange(isConnected());
    }
}

void ExLoggerClientSocketThreadBase::setExternalLoggerConnected(bool val)
{
    bool prevVal = m_externallogger_connected;
    m_externallogger_connected = val;
    if (prevVal != val)
    {
        notifyExternalLoggerConnectedChange(isExternalLoggerConnected());
    }
}

bool ExLoggerClientSocketThreadBase::sendDataFile(const std::vector<std::string> filefullPath)
{
    bool ret = false;

    int fileNum = static_cast<int>(filefullPath.size());
    for (int  i = 0 ; i < fileNum ; i++)
    {
        
        ExLoggerSendData* pSendData = sendDataMaker(filefullPath[i]);
        if (pSendData == nullptr)
        {
            ret = false;
            LDD_WARN_LOG("[%s] ExLogger(%s) send data null", __FUNCTION__, m_socketName.c_str());
            break;
        }
        int writelen = write(pSendData);
        if (writelen == -1)
        {
            ret = false;
            LDD_WARN_LOG("[%s] ExLogger(%s) send error(%llu) write(%d)", __FUNCTION__, m_socketName.c_str(), pSendData->size, writelen);
            delete pSendData;
            break;
        }
        else if (writelen != static_cast<int>(pSendData->size))
        {
            ret = false;
            LDD_WARN_LOG("[%s] ExLogger(%s) send error size(%llu) write(%d)", __FUNCTION__, m_socketName.c_str(), pSendData->size, writelen);
            delete pSendData;
            break;
        }
        else
        {
            ret = true;
            LDD_DEBUG_LOG("[%s] ExLogger(%s) send success size(%llu) write(%d)", __FUNCTION__, m_socketName.c_str(), pSendData->size, writelen);
            delete pSendData;
            pSendData = nullptr;
        }
    }
    return ret;
}

int ExLoggerClientSocketThreadBase::write(const ExLoggerSendData* pSendData)
{
    int ret = 0;
    if (isExternalLoggerConnected())
    {
        ret = ::send(m_socketd, pSendData->buff, pSendData->size, MSG_NOSIGNAL);
    }
    else
    {
        LDD_INFO_LOG("[%s] not write(%s) : 'disconnected'", __FUNCTION__, m_socketName.c_str());
    }
    return ret;
}

void ExLoggerClientSocketThreadBase::connectRetry()
{
    bool connected;
    do {
        connected = connect();
        if (!connected)
        {
            LDD_INFO_LOG("[%s] ExLogger socket(%s) don't connect.(errno:%d)", __FUNCTION__, m_socketName.c_str(), errno);
            std::this_thread::sleep_for(std::chrono::milliseconds(100));
        }
        else
        {
            LDD_INFO_LOG("[%s] ExLogger socket(%s) is connected", __FUNCTION__, m_socketName.c_str());
            setConnected(true);
        }
    } while (!connected);
}

bool ExLoggerClientSocketThreadBase::connect()
{
    m_socketd = socket_local_client(m_socketName.c_str(), ANDROID_SOCKET_NAMESPACE_RESERVED, SOCK_STREAM);
    return (m_socketd != INVALID_SOCKET) ? true : false;
}

void ExLoggerClientSocketThreadBase::threadProc()
{
    const int kInfiniteTimeout = -1; 
    const int kNumberOfDescriptors = 1;
    struct pollfd fds[kNumberOfDescriptors];

    if (!isConnected())
    {
        connectRetry();
    }
    else
    {
        LDD_INFO_LOG("[%s] (%s) poll..", __FUNCTION__, m_socketName.c_str());
        fds[0].fd = m_socketd;
        fds[0].events = POLLIN;
        int action = ::poll(fds, kNumberOfDescriptors, kInfiniteTimeout);

        LDD_INFO_LOG("[%s] (%s) poll action(%d)", __FUNCTION__, m_socketName.c_str(), action);

        if (action > 0)
        {
            if (fds[0].revents & POLLIN)
            {
                onReadyRead();
            }
        }
    }
}

void ExLoggerClientSocketThreadBase::onReadyRead()
{
    char c;
    auto bytes = ::recv(m_socketd, &c, 1, MSG_PEEK);
    if (0 == bytes)
    {
        
        setConnected(false);
        ::close(m_socketd);
    }
    else
    {
        readMessage();
    }
}

void ExLoggerClientSocketThreadBase::readMessage()
{
    auto data = read();

    for (size_t i = 0; i < data.size(); i++)
    {
        uint8_t result = data[i];
        bool isResultData = false; 

        switch (result)
        {
        case LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_CONNECTED:
            LDD_INFO_LOG("[%s] (%s) Received message: data[%zu] 'state connected'", __FUNCTION__, m_socketName.c_str(), i);
            setExternalLoggerConnected(true);
            break;
        case LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_DISCONNECTED:
            LDD_INFO_LOG("[%s] (%s) Received message: data[%zu] 'state disconnected'", __FUNCTION__, m_socketName.c_str(), i);
            setExternalLoggerConnected(false);
            break;
        case LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS:
            isResultData = true;
            LDD_DEBUG_LOG("[%s] (%s) Received message: data[%zu] 'result 0x%02x' ... SUCCESS", __FUNCTION__, m_socketName.c_str(), i, result);
            break;
        case LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_DISCONNECTED:
        case LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SEND_ERROR:
        case LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_EPIPE:
        case LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_OTHER_ERROR:
            isResultData = true;
            LDD_INFO_LOG("[%s] (%s) Received message: data[%zu] 'result 0x%02x' ... DISCONNECTED, SEND_ERROR, EPIPE, OTHER_ERROR", __FUNCTION__, m_socketName.c_str(), i, result);
            break;
        default:
            break;
        }

        if (isResultData)
        {
            
            std::lock_guard<std::mutex> lk(mtx_resultResultWaiting);
            if (m_sendResultTimeoutThread)
            {
                m_sendResultTimeoutThread->setSendResult(result);
                m_sendResultTimeoutThread->notifyComplete();
            }
            else
            {
                
                LDD_INFO_LOG("[%s] (%s) Received message: data[%zu] 'result 0x%02x' discard", __FUNCTION__, m_socketName.c_str(), i, result);
            }
        }
    }
}

std::vector<uint8_t> ExLoggerClientSocketThreadBase::read() const
{
    const uint32_t kMaxBufferLength = 1024;
    uint8_t buffer[kMaxBufferLength] = {0};
    std::vector<uint8_t> data;

    int bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, 0);
    data.reserve(bytes_read);
    std::copy(buffer, buffer + bytes_read, std::back_inserter(data));

    while (bytes_read == kMaxBufferLength)
    {
        bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, MSG_DONTWAIT);
        std::copy(buffer, buffer + bytes_read, std::back_inserter(data));
    }

    return data;
}

uint8_t ExLoggerClientSocketThreadBase::sendExternalLoggerResultWaiting()
{
    uint8_t sendResult = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_NONE;

    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    m_sendResultTimeoutThread = new ExLoggerSendResultTimeoutThread(15 * 1000); 
    m_sendResultTimeoutThread->threadStart();
    m_sendResultTimeoutThread->threadJoin();

    LDD_DEBUG_LOG("[%s] (%s) m_sendResultTimeoutThread->threadJoin() exit... ExecResult[%s] SendResult[0x%02x]", __FUNCTION__, m_socketName.c_str(), m_sendResultTimeoutThread->getExecResult().c_str(), m_sendResultTimeoutThread->getSendResult());

    
    std::lock_guard<std::mutex> lk(mtx_resultResultWaiting);

    
    sendResult = m_sendResultTimeoutThread->getSendResult();
    if ((m_sendResultTimeoutThread->getExecResult() == LDD_THREAD_EXEC_RESULT_SUCCESS) &&
        (sendResult == LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS))
    {
        
        
    }
    else
    {
        LDD_INFO_LOG("[%s] (%s) result: ExecResult[%s] SendResult[0x%02x]", __FUNCTION__, m_socketName.c_str(), m_sendResultTimeoutThread->getExecResult().c_str(), m_sendResultTimeoutThread->getSendResult());
    }

    delete m_sendResultTimeoutThread;
    m_sendResultTimeoutThread = nullptr;

    LDD_DEBUG_LOG("[%s] end with sendResult=0x%02x.", __FUNCTION__, sendResult);

    return sendResult;
}

} 
} 
} 
