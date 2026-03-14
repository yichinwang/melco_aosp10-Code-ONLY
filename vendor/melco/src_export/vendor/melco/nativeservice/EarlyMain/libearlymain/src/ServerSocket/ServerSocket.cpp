/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "EarlyServerSocket.h"

#include <cutils/sockets.h>
#include <fcntl.h>
#include <poll.h>
#include <selinux/selinux.h>
#include <string.h>
#include <sys/eventfd.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/un.h>
#include <unistd.h>

#include <algorithm>
#include <cassert>
#include <mutex>
#include <thread>

#include "EarlySocket.h"

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

// Dummy implementation of getpeercon function, because it is not available for host
// architecture.
#ifdef HOST
int getpeercon(int, char**) { return 0; }
#endif

namespace {
// defines the maximum length to which the queue of
// pending connections for socket may grow
const int kBacklog = 5;
const std::string socketDir = "/early_services/dev/socket/";
}  // namespace

bool setBlockingMode(int fd, bool blocking)
{
    const bool result = true;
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
        common::EarlyLogW(EARLYMAIN_TAG, "EarlyServerSocket: Can't get security context socket %d.",
                          fd);

        return "";
    }

    if (securityContext == nullptr) {
        common::EarlyLogW(EARLYMAIN_TAG,
                          "EarlyServerSocket: security context is NULL for socket %d.", fd);

        return "";
    }

    const std::string securityContextStr{securityContext};

    freecon(securityContext);

    return securityContextStr;
}

EarlyServerSocket::EarlyServerSocket(const std::string& socketName,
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

EarlyServerSocket::EarlyServerSocket(
    const std::string& socketName,
    const std::unordered_set<std::string>& securityContextExceptions,
    onStart_t onStart,  // = onStart_t()
    onStop_t onStop)    // = onStop_t()
    : m_socketName(socketName)
    , m_securityContextExceptions{securityContextExceptions}
    , m_onStart(onStart)
    , m_onStop(onStop)
    , m_socketd(-1)
    , m_sockets()
    , m_stopfd(-1)
{
}

EarlyServerSocket::~EarlyServerSocket()
{
    if (m_socketd != -1) {
        close(m_socketd);
    }
    if (m_stopfd != -1) {
        close(m_stopfd);
    }
}

bool EarlyServerSocket::start(onNewConnection_t onNewConnection,
                              onConnectionClosed_t onConnectionClosed,
                              onReadyRead_t onReadyRead)
{
    int rc;
    struct sockaddr_un addr;

    memset(&addr, 0, sizeof(addr));
    addr.sun_family = AF_UNIX;
    const std::string socketPath = socketDir + m_socketName;
    strncpy(addr.sun_path, socketPath.c_str(), sizeof(addr.sun_path) - 1);
    unlink(addr.sun_path);

    m_socketd = socket(AF_UNIX, SOCK_STREAM, 0);
    if (m_socketd < 0) {
        common::EarlyLogE(EARLYMAIN_TAG, "EarlyServerSocket: Can't get socket.");
        return false;
    }

    rc = bind(m_socketd, (struct sockaddr*)&addr, sizeof(addr));
    if (rc < 0) {
        common::EarlyLogE(EARLYMAIN_TAG, "EarlyServerSocket: bind() failed, errno: %s.",
                          strerror(errno));
        return false;
    }

    if (chmod(addr.sun_path, 0777)) {
        common::EarlyLogW(EARLYMAIN_TAG,
                          "EarlyServerSocket: Can't change a file's mode, errno: %s.",
                          strerror(errno));
    }

    m_stopfd = eventfd(0, 0);

    // set listening socket to non-blocking mode,
    // in order to be able accept all queued connections
    if (setBlockingMode(m_socketd, false) == false) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "EarlyServerSocket: Can't set listening socket to non-blocking mode.");
        return false;
    }
    listen(m_socketd, kBacklog);

    if (m_onStart) {
        m_onStart();
    }

    bool socketsCountChanged = true;
    while (true) {
        std::vector<struct pollfd> fds;

        if (std::numeric_limits<std::size_t>::max() - m_sockets.size() >= 2U) {
            fds.reserve(m_sockets.size() + 2);  // +2 for listening socket and stop event descriptor
        }
        else {
            common::EarlyLogE(EARLYMAIN_TAG,
                              "EarlyServerSocket: Can`t reserve, sockets.size > map::max_size");
            return false;
        }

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
            common::EarlyLogD(EARLYMAIN_TAG, "EarlyServerSocket: See %zu sockets.",
                              m_sockets.size());
            socketsCountChanged = false;
        }

        const int kInfiniteTimeout = -1;
        const int action = poll(fds.data(), fds.size(), kInfiniteTimeout);
        if (action == -1) {
            common::EarlyLogD(EARLYMAIN_TAG, "EarlyServerSocket: poll() returned -1, errno = %s.",
                              strerror(errno));
            continue;
        }
        else {
            if (fds[0].revents & POLLIN) {
                common::EarlyLogD(EARLYMAIN_TAG, "EarlyServerSocket: Stop request received.");
                break;
            }
            if (fds[1].revents & POLLIN) {
                // incoming connections
                int client_socketd = -1;
                do {
                    client_socketd = accept(m_socketd, nullptr, nullptr);
                    if (client_socketd != -1) {
                        // Socket descriptor returned by accept inherited the non-blocking mode.
                        // Put it back to blocking mode to keep legacy behavior(EarlySocket::read
                        // method implements blocking read). NOTE: In fact, sockets created by
                        // EarlyServerSocket should not need blocking read and the existance of the
                        // blocking read method should be revised. Probably there is a need of
                        // splitting the current Socket functionality into two classes - a socket
                        // created by the EarlyServerSocket and another socket class where the
                        // client code sets the blocking mode.

                        const std::string securityContext = getPeerSecurityContext(client_socketd);

                        if (securityContext.empty()) {
                            close(client_socketd);
                            continue;
                        }

                        if (!m_securityContextExceptions.count(securityContext) &&
                            m_securityContexts.count(securityContext)) {
                            common::EarlyLogE(EARLYMAIN_TAG,
                                              "EarlyServerSocket: Security context for socket %d "
                                              "is already present '%s'",
                                              client_socketd, securityContext.c_str());
                            close(client_socketd);
                            continue;
                        }

                        if (setBlockingMode(client_socketd, true) == false) {
                            common::EarlyLogD(
                                EARLYMAIN_TAG,
                                "EarlyServerSocket: Can't set socket %d to blocking mode.",
                                client_socketd);
                            close(client_socketd);
                            continue;
                        }

                        common::EarlyLogD(
                            EARLYMAIN_TAG,
                            "EarlyServerSocket: Accepted new socket - %d, security_context - '%s'.",
                            client_socketd, securityContext.c_str());

                        m_securityContexts.insert(securityContext);
                        m_sockets.insert(
                            std::make_pair(client_socketd, new EarlySocket(client_socketd)));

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
                    const ssize_t length = recv((*i).fd, &c, 1, MSG_PEEK);
                    if (length == 0) {
                        // client disconnected
                        std::string securityContext = getPeerSecurityContext((*i).fd);
                        common::EarlyLogD(EARLYMAIN_TAG,
                                          "Closing connection with %d, security context - '%s'.",
                                          (*i).fd, securityContext.c_str());
                        auto s = m_sockets.at((*i).fd);
                        if (onConnectionClosed) {
                            onConnectionClosed(s);
                        }
                        m_sockets.erase((*i).fd);
                        m_securityContexts.erase(securityContext);
                        socketsCountChanged = true;
                    }
                    else {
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

void EarlyServerSocket::stop()
{
    uint64_t stopFlag = 1U;
    (void)write(m_stopfd, &stopFlag, sizeof(uint64_t));
}

void EarlyServerSocket::initialize(onStart_t onStart, onStop_t onStop)
{
    m_onStart = onStart;
    m_onStop = onStop;
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
