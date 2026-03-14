/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServerSocket.h"

#include <cutils/sockets.h>
#include <fcntl.h>
#include <poll.h>
#include <selinux/selinux.h>
#include <sys/eventfd.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/un.h>
#include <unistd.h>

#include <algorithm>
#include <cassert>
#include <mutex>
#include <thread>

#include "Log.h"
#include "Socket.h"
#include "libMelcoCommon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {
namespace {

// Dummy implementation of getpeercon function, because it is not available for host
// architecture.
#ifdef HOST
int getpeercon(int, char**) { return 0; }
#endif

// defines the maximum length to which the queue of
// pending connections for socket may grow
const int kBacklog = 5;

bool setBlockingMode(int fd, bool blocking)
{
    bool result = true;
    const int flags = fcntl(fd, F_GETFL, 0);

    if ((flags & O_NONBLOCK) && !blocking) {
        return result;
    }
    if (!(flags & O_NONBLOCK) && blocking) {
        return result;
    }
    return (fcntl(fd, F_SETFL, blocking ? flags ^ O_NONBLOCK : flags | O_NONBLOCK) == 0);
}

std::string getPeerSecurityContext(int fd)
{
    char* securityContext;

    if (getpeercon(fd, &securityContext)) {
        MLOGW(FunctionID::common_lib, LogID::CantGetSocketSecurityContext, fd);

        return "";
    }

    const std::string securityContextStr{securityContext};

    freecon(securityContext);

    return securityContextStr;
}

}  // namespace

ServerSocket::ServerSocket(const std::string& socketName,
                           onStart_t onStart /* = onStart_t()*/,
                           onStop_t onStop /* = onStop_t()*/)
    : m_socketName(socketName)
    , m_onStart(onStart)
    , m_onStop(onStop)
    , m_socketd(-1)
    , m_sockets()
    , m_stopfd(-1)
{
}

ServerSocket::ServerSocket(const std::string& socketName,
                           const std::unordered_set<std::string>& securityContextExceptions,
                           onStart_t onStart /* = onStart_t()*/,
                           onStop_t onStop /* = onStop_t()*/)
    : m_socketName(socketName)
    , m_securityContextExceptions{securityContextExceptions}
    , m_onStart(onStart)
    , m_onStop(onStop)
    , m_socketd(-1)
    , m_sockets()
    , m_stopfd(-1)
{
}

ServerSocket::~ServerSocket()
{
    if (m_socketd != -1) {
        close(m_socketd);
    }
    if (m_stopfd != -1) {
        close(m_stopfd);
    }
}

bool ServerSocket::start(onNewConnection_t onNewConnection,
                         onConnectionClosed_t onConnectionClosed,
                         onReadyRead_t onReadyRead)
{
    m_stopfd = eventfd(0, 0);
    m_socketd = android_get_control_socket(m_socketName.c_str());
    if (m_socketd < 0) {
        MLOGE(FunctionID::common_lib_error, LogID::CantGetSocket);
        return false;
    }

    // set listening socket to non-blocking mode,
    // in order to be able accept all queued connections
    if (setBlockingMode(m_socketd, false) == false) {
        MLOGD(FunctionID::common_lib, LogID::CantSetListenSocketToNonBlockingMode);
        return false;
    }
    listen(m_socketd, kBacklog);

    if (m_onStart) {
        m_onStart();
    }

    bool socketsCountChanged = true;
    while (true) {
        std::vector<struct pollfd> fds;
        fds.reserve(m_sockets.size() + 2);  // +2 for listening socket and stop event descriptor

        struct pollfd fd;
        fd.fd = m_stopfd;
        fd.events = POLLIN;
        fd.revents = 0;
        fds.push_back(fd);

        fd.fd = m_socketd;
        fd.events = POLLIN;
        fd.revents = 0;
        fds.push_back(fd);

        // add client sockets to the poll list
        for (auto i = m_sockets.begin(); i != m_sockets.end(); ++i) {
            struct pollfd fd;
            fd.fd = i->first;
            fd.events = POLLIN;
            fd.revents = 0;
            fds.push_back(fd);
        }

        if (socketsCountChanged) {
            MLOGD(FunctionID::common_lib, LogID::Listening, m_sockets.size());
            socketsCountChanged = false;
        }

        const int kInfiniteTimeout = -1;
        int action = poll(fds.data(), fds.size(), kInfiniteTimeout);
        if (action == -1) {
            MLOGD(FunctionID::common_lib, LogID::PollError, errno);
            continue;
        }
        else {
            if (fds[0].revents & POLLIN) {
                MLOGD(FunctionID::common_lib, LogID::StopRequest);
                break;
            }
            if (fds[1].revents & POLLIN) {
                // incoming connections
                int client_socketd = -1;
                do {
                    client_socketd = accept(m_socketd, nullptr, nullptr);
                    if (client_socketd != -1) {
                        // Socket descriptor returned by accept inherited the non-blocking mode.
                        // Put it back to blocking mode to keep legacy behavior(Socket::read method
                        // implements blocking read). NOTE: In fact, sockets created by ServerSocket
                        // should not need blocking read and the existance of the blocking read
                        // method should be revised. Probably there is a need of splitting the
                        // current Socket functionality into two classes - a socket created by the
                        // ServerSocket and another socket class where the client code sets the
                        // blocking mode.

                        const std::string securityContext = getPeerSecurityContext(client_socketd);

                        if (securityContext.empty()) {
                            close(client_socketd);
                            continue;
                        }

                        if (!m_securityContextExceptions.count(securityContext) &&
                            m_securityContexts.count(securityContext)) {
                            MLOGW(FunctionID::common_lib_error,
                                  LogID::SocketSecurityContextIsPresent, client_socketd,
                                  securityContext.c_str());
                            close(client_socketd);
                            continue;
                        }

                        if (setBlockingMode(client_socketd, true) == false) {
                            MLOGD(FunctionID::common_lib, LogID::CantSetSocketToBlockingMode,
                                  client_socketd);
                            close(client_socketd);
                            continue;
                        }
                        MLOGD(FunctionID::common_lib, LogID::AcceptedNewClient, client_socketd,
                              securityContext.c_str());

                        m_securityContexts.insert(securityContext);
                        m_sockets.insert(std::make_pair(client_socketd,
                                                        new (std::nothrow) Socket(client_socketd)));

                        if (onNewConnection) {
                            onNewConnection(m_sockets.at(client_socketd));
                        }
                        socketsCountChanged = true;
                    }
                    else {
                        break;  // no more new clients
                    }
                } while (client_socketd != -1);
            }
            for (auto i = std::next(fds.begin(), 2); i != fds.end(); ++i) {
                if ((*i).revents & POLLIN) {
                    // io operation is available on a socket
                    char c;
                    ssize_t length = recv((*i).fd, &c, 1, MSG_PEEK);
                    if (length == 0) {
                        // client disconnected
                        std::string securityContext = getPeerSecurityContext((*i).fd);
                        MLOGD(FunctionID::common_lib, LogID::ClosingConnection, (*i).fd,
                              securityContext);
                        auto s = m_sockets.at((*i).fd);
                        if (onConnectionClosed) {
                            onConnectionClosed(s);
                        }
                        m_sockets.erase((*i).fd);
                        m_securityContexts.erase(securityContext);
                        socketsCountChanged = true;
                    }
                    else {
                        // can read from socket
                        MLOGV(FunctionID::common_lib, LogID::CanReadFromClient, (*i).fd);
                        auto s = m_sockets.at((*i).fd);
                        if (onReadyRead) {
                            onReadyRead(s);
                        }
                    }
                }
            }
        }
    }

    if (m_onStop) {
        m_onStop();
    }

    return true;
}

void ServerSocket::stop()
{
    uint64_t stopFlag = 1;
    (void)write(m_stopfd, &stopFlag, sizeof(uint64_t));
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
