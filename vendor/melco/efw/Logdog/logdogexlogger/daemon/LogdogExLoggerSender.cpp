/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "common/TcpServerSocket.h"
#include "LogdogExLoggerSender.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "Sender"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

const int kSendRetryMax = 100;
const int kSendRetryInterval = 100;

LogdogExLoggerSender::LogdogExLoggerSender(
        int port,
        IDataReceiver& receiver,
        ILogdogExLoggerStateCallback& callback)
    : m_serverSocket(new TcpServerSocket(port, receiver))
    , m_clientSocket(new Socket())
    , m_callback(callback)
{
}

LogdogExLoggerSender::~LogdogExLoggerSender()
{
}

void LogdogExLoggerSender::start()
{
    m_serverSocket->start();
}

void LogdogExLoggerSender::stop()
{
    m_serverSocket->stop();
}

bool LogdogExLoggerSender::isConnected()
{
    return m_clientSocket->valid();
}

void LogdogExLoggerSender::onNewConnection(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "[port:%d] client connected", m_serverSocket->getSocketPort());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SENDER_ON_NEW_CONNECTION, {m_serverSocket->getSocketPort()});

    m_clientSocket = sock;
    clearQueueMessage();

    
    m_callback.onConnectionStateChange(LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_CONNECTED);
}

void LogdogExLoggerSender::onCloseConnection(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "[port:%d] client disconnected", m_serverSocket->getSocketPort());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SENDER_ON_CLOSE_CONNECTION, {m_serverSocket->getSocketPort()});

    m_clientSocket.reset(new Socket());

    
    m_callback.onConnectionStateChange(LOGDOG_EXLOGGER_NOTIFY_MSG_STATE_DISCONNECTED);
}

void LogdogExLoggerSender::onReadyRead(std::shared_ptr<Socket> sock)
{
    LDD_LOGD(LOG_CLASSNAME, "[port:%d] client read", m_serverSocket->getSocketPort());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SENDER_ON_READY_READ, {m_serverSocket->getSocketPort()});

    
    auto data = sock->readAll();
}

void LogdogExLoggerSender::onQueueMessage()
{
    LOGDOG_EXLOGGER_SENDER_RESULT result;
    SenderMessage* msg;

    while (true)
    {
        {
            std::lock_guard<std::mutex> lock(m_mutex);
            if (m_queue.empty()) break;
            
            msg = m_queue.front();
            LDD_LOGD(LOG_CLASSNAME, "sender queue data.(len=%d)", msg->getSize());
        }

        
        result = send(msg->getData(), msg->getSize());

        LogdogExLoggerCyclicLog::LogOutI(LOGID_SENDER_SEND_RESULT,
            {m_serverSocket->getSocketPort(), result, msg->getSize()});

        
        sendComplete(result);

        {
            std::lock_guard<std::mutex> lock(m_mutex);
            
            if (msg == m_queue.front())
            {
                m_queue.pop();
                delete msg;
            }
        }
    }
}

bool LogdogExLoggerSender::pushRequest(SenderMessage* msg)
{
    bool ret = false;

    if (isConnected())
    {
        
        std::lock_guard<std::mutex> lock(m_mutex);
        m_queue.push(msg);

        
        m_serverSocket->notifyQueueMessage();
        ret = true;
    }
    else
    {
        LDD_LOGD(LOG_CLASSNAME, "[port:%d] disconnected", m_serverSocket->getSocketPort());
        LogdogExLoggerCyclicLog::LogOutI(LOGID_SENDER_PUSH_REQUEST_DISCONNECTED, {m_serverSocket->getSocketPort()});
    }

    return ret;
}

void LogdogExLoggerSender::clearQueueMessage()
{
    SenderMessage* msg;

    std::lock_guard<std::mutex> lock(m_mutex);
    while (!m_queue.empty())
    {
        
        msg = m_queue.front();
        m_queue.pop();
        delete msg;
    }
}

LOGDOG_EXLOGGER_SENDER_RESULT LogdogExLoggerSender::send(const uint8_t* data, int size)
{
    LOGDOG_EXLOGGER_SENDER_RESULT result = LOGDOG_EXLOGGER_SENDER_RESULT_ERROR;
    bool isRetry = false;
    int retryCount = 0;
    int i = 0;
    const uint32_t dummyBufLength = 64;
    uint8_t connectionCheck[dummyBufLength] = {0};

    do {
        
        int bytesRead = m_clientSocket->read(connectionCheck, dummyBufLength);

        if (isConnected())
        {
            int ret = m_clientSocket->write(&data[i], size - i);

            if (0 <= ret)
            {
                i += ret;
                if (size <= i)
                {
                    result = LOGDOG_EXLOGGER_SENDER_RESULT_SUCCESS;
                    isRetry = false;
                }
                else
                {
                    
                    LDD_LOGD(LOG_CLASSNAME, "[port:%d] send size:%d, data size:%d", m_serverSocket->getSocketPort(), i, size);
                    isRetry = true;
                }
            }
            else if (errno == EAGAIN || errno == EWOULDBLOCK)
            {
                if ((retryCount == 0) || ((retryCount % 10) == 1))
                {
                    
                    LogdogExLoggerCyclicLog::LogOutI(LOGID_SENDER_SEND_RETRY,
                        {m_serverSocket->getSocketPort(), retryCount});
                }

                retryCount++;
                if (retryCount < kSendRetryMax)
                {
                    
                    std::this_thread::sleep_for(std::chrono::milliseconds(kSendRetryInterval));
                    isRetry = true;
                }
                else
                {
                    
                    result = LOGDOG_EXLOGGER_SENDER_RESULT_RETRY_ERROR;
                    isRetry = false;
                    
                    m_serverSocket->disconnectClient(m_clientSocket->getFileDescriptor());
                }
            }
            else if (errno == EPIPE)
            {
                
                LogdogExLoggerCyclicLog::LogOutW(LOGID_SENDER_SEND_BROKEN_PIPE, {m_serverSocket->getSocketPort(), ret, errno});
                LDD_LOGD(LOG_CLASSNAME, "[port:%d] error - EPIPE: ret=%d, errno=%d", m_serverSocket->getSocketPort(), ret, errno);
                result = LOGDOG_EXLOGGER_SENDER_RESULT_EPIPE;
                isRetry = false;

                m_serverSocket->disconnectClient(m_clientSocket->getFileDescriptor());
            }
            else
            {
                
                LogdogExLoggerCyclicLog::LogOutW(LOGID_SENDER_SEND_OTHER_ERROR, {m_serverSocket->getSocketPort(), ret, errno});
                LDD_LOGD(LOG_CLASSNAME, "[port:%d] Other error: ret=%d, errno=%d", m_serverSocket->getSocketPort(), ret, errno);
            }
        }
        else
        {
            LogdogExLoggerCyclicLog::LogOutW(LOGID_SENDER_SEND_RESULT_DISCONNECTED, {isConnected(), bytesRead, errno, isRetry});
            LDD_LOGE(LOG_CLASSNAME, "[port:%d] disconnected: isConnected()=%d, bytesRead=%d, errno=%d, isRetry=%d", m_serverSocket->getSocketPort(), isConnected(), bytesRead, errno, isRetry);

            result = LOGDOG_EXLOGGER_SENDER_RESULT_DISCONNECTED;
            isRetry = false;
        }
    } while (isRetry);

    LDD_LOGD(LOG_CLASSNAME, "[port:%d] log send result:%d, retryCount:%d", m_serverSocket->getSocketPort(), result, retryCount);
    return result;
}

void LogdogExLoggerSender::sendComplete(LOGDOG_EXLOGGER_SENDER_RESULT result)
{
    LDD_LOGD(LOG_CLASSNAME, "[port:%d] result=%d", m_serverSocket->getSocketPort(), result);
    LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT ret;

    switch (result)
    {
    case LOGDOG_EXLOGGER_SENDER_RESULT_SUCCESS:
        ret = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS;
        break;
    case LOGDOG_EXLOGGER_SENDER_RESULT_DISCONNECTED:
        ret = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_DISCONNECTED;
        break;
    case LOGDOG_EXLOGGER_SENDER_RESULT_ERROR:
    case LOGDOG_EXLOGGER_SENDER_RESULT_RETRY_ERROR:
        ret = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SEND_ERROR;
        break;
    case LOGDOG_EXLOGGER_SENDER_RESULT_EPIPE:
        ret = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_EPIPE;
        break;
    default:
        ret = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_OTHER_ERROR;
        break;
    }

    LDD_LOGD(LOG_CLASSNAME, "[port:%d] ret=0x%02x", m_serverSocket->getSocketPort(), ret);
    m_callback.onSendComplete(ret);
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
