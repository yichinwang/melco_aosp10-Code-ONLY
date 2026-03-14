/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <sys/eventfd.h>
#include <poll.h>
#include <unistd.h>
#include <chrono>
#include <thread>

#include "DebugAuthClient.h"
#include "DAuthProtocol.h"
#include "LibDAuthLog.h"

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::dauth;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauthlib {

DebugAuthClient::DebugAuthClient(notifyFunction_t onNotify):
    m_notify_handler(onNotify), m_started(false)
{
}

DebugAuthClient::~DebugAuthClient()
{
    m_started = false;
    stopNotificationThread();
}

bool DebugAuthClient::connect()
{
    bool connected;
    uint32_t conn_attempts_number = CONNECTION_ATTEMPTS_LIMIT;
    m_socket = std::make_unique<Socket>();

    do
    {
        MLOGD(LogFuncId::DAUTH_LIB, WaitingForConnection, DAUTH_SOCK_NAME, conn_attempts_number);
        connected = m_socket->connect(DAUTH_SOCK_NAME);
        uint32_t checkValue = conn_attempts_number - 1;
        if (checkValue < conn_attempts_number)
        {
            --conn_attempts_number;
        }

        if (!connected || !m_socket->valid())
        {
            std::this_thread::sleep_for(std::chrono::seconds(1));
        }
    } while (!connected && conn_attempts_number != 0u);

    startNotificationThread();

    return connected;
}

void DebugAuthClient::start()
{
    MLOGD(LogFuncId::DAUTH_LIB, Start, getpid());
    if (m_started == false)
    {
        m_started = true;
        InitializeLibDAuthLogMessages();
        m_thread = std::make_unique<std::thread>(std::bind(&DebugAuthClient::connect, this));
    }
    else
    {
        MLOGW(LogFuncId::DAUTH_LIB, NotificationThreadAlreadyStarted);
    }
}


void DebugAuthClient::stop()
{
    MLOGD(LogFuncId::DAUTH_LIB, Stop, getpid());
    if (m_started)
    {
        m_started = false;
        stopNotificationThread();

        TerminateLibDAuthLogMessages();
    }
    else
    {
        MLOGW(LogFuncId::DAUTH_LIB, NotificationThreadNotStarted);
    }
}

void DebugAuthClient::startNotificationThread()
{
    MLOGD(LogFuncId::DAUTH_LIB, NotificationThreadStarted);
    poll();
}

void DebugAuthClient::stopNotificationThread()
{
    if (m_thread->joinable())
    {
        m_thread->join();
    }
    else
    {
        MLOGW(LogFuncId::DAUTH_LIB, ThreadNotJoinable);
    }
    m_socket->disconnect();
    MLOGD(LogFuncId::DAUTH_LIB, NotificationThreadStopped);
}

void DebugAuthClient::poll()
{
    const int kNumberOfDescriptors = 1;
    const int kTimeoutMillis = 1000;
    struct pollfd fds[kNumberOfDescriptors];

    fds[0].fd = m_socket->getFileDescriptor();
    fds[0].events = POLLIN;

    while (m_started)
    {
        int action = ::poll(fds, kNumberOfDescriptors, kTimeoutMillis);

        if (action == -1)
        {
            MLOGW(LogFuncId::DAUTH_LIB, PollFailed, errno);
            continue;
        }

        if (fds[0].revents & POLLIN)
        {
            onDataReady();
        }
    }
}

void DebugAuthClient::onDataReady()
{
    if (m_notify_handler != nullptr)
    {
        auto data = m_socket->readAll();
        auto parser = std::make_unique<DAuthMessageParser>();
        std::vector<DAuthMessage> msgs = parser->parse(data);

        for (auto msg: msgs)
        {
            DAuthMessageContent msgContent;
            common::unpack(msg.data(), msgContent);
            switch (msg.type())
            {
                case DAuthMessageType::SECURITYFUNCTIONON:
                {
                    MLOGD(LogFuncId::DAUTH_LIB, MessageReceived, "ON ", msgContent.seqId, getpid());
                    m_notify_handler(true, msgContent.seqId);
                    break;
                }
                case DAuthMessageType::SECURITYFUNCTIONOFF:
                {
                    MLOGD(LogFuncId::DAUTH_LIB, MessageReceived, "OFF", msgContent.seqId, getpid());
                    m_notify_handler(false, msgContent.seqId);
                    break;
                }
                default:
                    break;
            }
        }
    }
}

IDebugAuthClient*
DebugAuthSocketBuilder::createDebugAuthClient(notifyFunction_t onNotify)
{
    DebugAuthClient* dauth = new (std::nothrow) DebugAuthClient(onNotify);
    return dauth;
}

} /* namespace dauthlib */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
