/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <unistd.h>
#include <sys/epoll.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <sys/stat.h>
#include <sys/eventfd.h>
#include <cutils/sockets.h>
#include <sys/prctl.h>

#include "TcpServerSocket.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "TcpServerSocket"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

const int kBacklog = 1;
const int kInfiniteTimeout = -1; 
const int kMaxEventSize = 4;

TcpServerSocket::TcpServerSocket(int port, IDataReceiver& receiver)
    : m_port(port)
    , m_receiver(receiver)
    , m_socketd(INVALID_SOCKET)
    , m_sockets()
    , m_connected(false)
    , m_epoll_fd(INVALID_SOCKET)
    , m_stop_fd(INVALID_SOCKET)
    , m_queue_fd(INVALID_SOCKET)
{
}

TcpServerSocket::~TcpServerSocket()
{
    stop();
}

void TcpServerSocket::start()
{
    if (createSocket())
    {
        m_epoll_fd = epoll_create(kMaxEventSize);
        m_stop_fd = eventfd(0, O_NONBLOCK);
        m_queue_fd = eventfd(0, O_NONBLOCK);

        
        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        ev.events = EPOLLIN;
        ev.data.fd = m_stop_fd;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, m_stop_fd, &ev);

        
        ev.events = EPOLLIN;
        ev.data.fd = m_queue_fd;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, m_queue_fd, &ev);

        
        ev.events = EPOLLIN;
        ev.data.fd = m_socketd;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, m_socketd, &ev);

        
        m_server_thread = std::thread(&TcpServerSocket::run, this);
    }
    else
    {
        LDD_LOGD(LOG_CLASSNAME, "[port:%d] createSocket error", m_port);
    }
}

void TcpServerSocket::stop()
{
    if (m_server_thread.joinable())
    {
        notifyStop();
        m_server_thread.join();
    }
    if (m_epoll_fd != INVALID_SOCKET)
    {
        ::close(m_epoll_fd);
    }
    if (m_stop_fd != INVALID_SOCKET)
    {
        ::close(m_stop_fd);
    }
    if (m_queue_fd != INVALID_SOCKET)
    {
        ::close(m_queue_fd);
    }
    if (m_socketd != INVALID_SOCKET)
    {
        ::close(m_socketd);
    }
    for (auto i = m_sockets.begin(); i != m_sockets.end(); ++i)
    {
        ::close(i->first);
    }
}

bool TcpServerSocket::createSocket()
{
    LDD_LOGD(LOG_CLASSNAME, "[port:%d] create socket", m_port);
    bool bRet = true;

    m_socketd = ::socket(AF_INET, SOCK_STREAM, IPPROTO_TCP);
    if (m_socketd < 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] socket error(%d)", m_port, errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_ERROR, {m_port, errno});
        bRet = false;
    }

    int val = 1;
    if (::setsockopt(m_socketd, SOL_SOCKET, SO_REUSEADDR, &val, sizeof(val)) < 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] setsockopt error(%d)", m_port, errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_SETSOCKOPT_ERROR, {m_port, errno});
        bRet = false;
    }

    int flags;
    if ((flags = ::fcntl(m_socketd, F_GETFL, 0)) != -1)
    {
        flags |= O_NONBLOCK;
        if (::fcntl(m_socketd, F_SETFL, O_NONBLOCK) < 0)
        {
            LDD_LOGE(LOG_CLASSNAME, "[port:%d] fcntl set error(%d)", m_port, errno);
            LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_SETFCNTL_ERROR, {m_port, errno});
            bRet = false;
        }
    }
    else
    {
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] fcntl get error(%d)", m_port, errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_GETFCNTL_ERROR, {m_port, errno});
        bRet = false;
    }

    struct sockaddr_in server;
    memset(&server, 0, sizeof(server));
    server.sin_family = AF_INET;
    server.sin_port = htons(m_port);
    server.sin_addr.s_addr = INADDR_ANY;
    if (::bind(m_socketd, (struct sockaddr *)&server, sizeof(server)) < 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] bind error(%d)", m_port, errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_BIND_ERROR, {m_port, errno});
        bRet = false;
    }

    if (::listen(m_socketd, kBacklog) < 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] listen error(%d)", m_port, errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_LISTEN_ERROR, {m_port, errno});
        bRet = false;
    }

    return bRet;
}

void TcpServerSocket::accept()
{
    int client = ::accept(m_socketd, nullptr, nullptr);

    if ((client != INVALID_SOCKET) && !m_connected)
    {
        
        m_connected = true;
        m_sockets.insert(std::make_pair(client, new Socket(client)));

        int flags;
        if ((flags = ::fcntl(client, F_GETFL, 0)) != -1)
        {
            flags |= O_NONBLOCK;
            if (::fcntl(client, F_SETFL, O_NONBLOCK) < 0)
            {
                LDD_LOGE(LOG_CLASSNAME, "[port:%d] client: fcntl set error(%d)", m_port, errno);
                LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_SETFCNTL_ERROR, {m_port, errno});
            }
        }
        else
        {
            LDD_LOGE(LOG_CLASSNAME, "[port:%d] client: fcntl get error(%d)", m_port, errno);
            LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_GETFCNTL_ERROR, {m_port, errno});
        }

         
        m_receiver.onNewConnection(m_sockets.at(client));

        
        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        ev.events = EPOLLIN;
        ev.data.fd = client;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, client, &ev);
    }
    else
    {
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] accept error(%d) connected(%d)", m_port, errno, m_connected);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_ACCEPT_ERROR, {m_port, errno, m_connected});
        m_connected = false;
        if (client != INVALID_SOCKET)
        {
            ::close(client);
        }
    }
}

void TcpServerSocket::receive(int client)
{
    char c;
    auto bytes = ::recv(client, &c, 1, MSG_PEEK);
    auto s = m_sockets.at(client);

    if (0 == bytes)
    {
        
        m_connected = false;
        m_sockets.erase(client);

        
        m_receiver.onCloseConnection(s);

        
        epoll_ctl(m_epoll_fd, EPOLL_CTL_DEL, client, nullptr);
        ::close(client);
    }
    else if (0 < bytes)
    {
        
        m_receiver.onReadyRead(s);
    }
    else
    {
        LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_RECEIVE_ERROR, {m_port, static_cast<int>(bytes), errno});
        LDD_LOGE(LOG_CLASSNAME, "[port:%d] ::recv() returns %ld, errno=%d", m_port, bytes, errno);
    }
}

void TcpServerSocket::disconnectClient(int client)
{
    auto s = m_sockets.at(client);

    LDD_LOGD(LOG_CLASSNAME, "[port:%d] disconnectClient(%d)", m_port, client);
    LogdogExLoggerCyclicLog::LogOutW(LOGID_TCP_SERVER_SOCKET_DISCONNECT_CLIENT, {m_port, client});

    
    m_connected = false;
    m_sockets.erase(client);

    
    m_receiver.onCloseConnection(s);

    
    epoll_ctl(m_epoll_fd, EPOLL_CTL_DEL, client, nullptr);
    ::close(client);
}

void TcpServerSocket::receiveQueue(int fd)
{
    uint64_t flag;
    (void)::read(fd, &flag, sizeof(flag));

    
    m_receiver.onQueueMessage();
}

void TcpServerSocket::run()
{
    LDD_LOGD(LOG_CLASSNAME, "[port:%d] thread start", m_port);
    LogdogExLoggerCyclicLog::LogOutI(LOGID_TCP_SERVER_SOCKET_THREAD_START, {m_port});

    prctl(PR_SET_NAME, "tcpserversock", nullptr, nullptr, nullptr);

    struct epoll_event ev[kMaxEventSize];
    bool isRunning = true;

    while (isRunning)
    {
        memset(ev, 0, sizeof(ev));
        int res = epoll_wait(m_epoll_fd, ev, kMaxEventSize, kInfiniteTimeout);

        if (-1 == res)
        {
            continue;
        }
        if (0 == res)
        {
            
            continue;
        }

        
        

        for (int i = 0; i < res; i++)
        {
            if (ev[i].events & EPOLLIN)
            {
                int fd = ev[i].data.fd;

                if (fd == m_stop_fd)
                {
                    
                    isRunning = false;
                    break;
                }
                else if (fd == m_queue_fd)
                {
                    receiveQueue(fd);
                }
                else if (fd == m_socketd)
                {
                    
                    accept();
                }
                else
                {
                    
                    receive(fd);
                }
            }
        }
    }

    LDD_LOGD(LOG_CLASSNAME, "[port:%d] thread end", m_port);
}

void TcpServerSocket::notifyStop()
{
    uint64_t stopFlag = 1;
    (void)::write(m_stop_fd, &stopFlag, sizeof(uint64_t));
}

void TcpServerSocket::notifyQueueMessage()
{
    uint64_t eventFlag = 1;
    (void)::write(m_queue_fd, &eventFlag, sizeof(eventFlag));
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
