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
#include <selinux/selinux.h>
#include <sys/prctl.h>

#include "ServerSocket.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "ServerSocket"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

const int kBacklog = 1;
const int kInfiniteTimeout = -1; 
const int kMaxEventSize = 3;
static const char CLIENT_LOGDOGD_CONTEXT[] = "u:r:logdogd:s0";

ServerSocket::ServerSocket(const std::string socketName, IDataReceiver& receiver)
    : m_socketName(socketName)
    , m_receiver(receiver)
    , m_socketd(INVALID_SOCKET)
    , m_sockets()
    , m_connected(false)
    , m_epoll_fd(-1)
    , m_stop_fd(INVALID_SOCKET)
{
}

ServerSocket::~ServerSocket()
{
    stop();
}

void ServerSocket::start()
{
    if (createSocket())
    {
        m_epoll_fd = epoll_create(kMaxEventSize);
        m_stop_fd = eventfd(0, O_NONBLOCK);

        
        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        ev.events = EPOLLIN;
        ev.data.fd = m_stop_fd;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, m_stop_fd, &ev);

        
        ev.events = EPOLLIN;
        ev.data.fd = m_socketd;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, m_socketd, &ev);

        
        m_server_thread = std::thread(&ServerSocket::run, this);
    }
    else
    {
        LDD_LOGD(LOG_CLASSNAME, "[sock:%s] createSocket error", m_socketName.c_str());
    }
}

void ServerSocket::stop()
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
    if (m_socketd != INVALID_SOCKET)
    {
        ::close(m_socketd);
    }
    for (auto i = m_sockets.begin(); i != m_sockets.end(); ++i)
    {
        ::close(i->first);
    }
}

bool ServerSocket::createSocket()
{
    bool bRet = true;

    m_socketd = android_get_control_socket(m_socketName.c_str());
    if (m_socketd < 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "[sock:%s] socket error(%d)", m_socketName.c_str(), errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_SERVER_SOCKET_ERROR, {errno});
        bRet = false;
    }

    if (::listen(m_socketd, kBacklog) < 0)
    {
        LDD_LOGE(LOG_CLASSNAME, "[sock:%s] listen error(%d)", m_socketName.c_str(), errno);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_SERVER_SOCKET_LISTEN_ERROR, {errno});
        bRet = false;
    }

    return bRet;
}

bool ServerSocket::checkClient(int fd)
{
    bool bRet = false;
    char *context = nullptr;

    if (getpeercon(fd, &context) == 0)
    {
        LDD_LOGD(LOG_CLASSNAME, "[sock:%s] client context(%s)", m_socketName.c_str(), context);

        
        if (strcmp(context, CLIENT_LOGDOGD_CONTEXT) == 0)
        {
            bRet = true;
        }

        freecon(context);
    }

    return bRet;
}

void ServerSocket::accept()
{
    int client = ::accept(m_socketd, nullptr, nullptr);

    if (checkClient(client) && !m_connected)
    {
        
        m_connected = true;
        m_sockets.insert(std::make_pair(client, new Socket(client)));

        
        m_receiver.onNewConnection(m_sockets.at(client));

        
        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        ev.events = EPOLLIN;
        ev.data.fd = client;
        epoll_ctl(m_epoll_fd, EPOLL_CTL_ADD, client, &ev);
    }
    else
    {
        LDD_LOGD(LOG_CLASSNAME, "[sock:%s] accept error(%d) connected(%d)", m_socketName.c_str(), errno, m_connected);
        LogdogExLoggerCyclicLog::LogOutW(LOGID_SERVER_SOCKET_ACCEPT_ERROR, {errno, m_connected});
        close(client);
    }
}

void ServerSocket::receive(int client)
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
    else
    {
        
        m_receiver.onReadyRead(s);
    }
}

void ServerSocket::run()
{
    LDD_LOGD(LOG_CLASSNAME, "[sock:%s] thread start", m_socketName.c_str());
    LogdogExLoggerCyclicLog::LogOutI(LOGID_SERVER_SOCKET_THREAD_START, {m_socketName}, {16});

    prctl(PR_SET_NAME, "serversocket", nullptr, nullptr, nullptr);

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
}

void ServerSocket::notifyStop()
{
    uint64_t stopFlag = 1;
    (void)::write(m_stop_fd, &stopFlag, sizeof(uint64_t));
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
