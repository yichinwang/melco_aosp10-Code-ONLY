/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "EarlyCamServerSocket.h"
#include "EarlyCamSocket.h"
#include "LogConstants.h"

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

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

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
        EarlyLogW("EarlyCamServerSocket: Can't get security context socket %d", fd);
        return "";
    }

    const std::string securityContextStr{securityContext};
    freecon(securityContext);

    return securityContextStr;
}

EarlyCamServerSocket::EarlyCamServerSocket(const std::string& socketName,
                                           onStartFn onStart /* = onStartFn()*/,
                                           onStopFn onStop /* = onStopFn()*/)
    : mSocketName(socketName)
    , mOnStart(onStart)
    , mOnStop(onStop)
    , mSocketDescriptor(-1)
    , mSockets()
    , mStopDescriptor(-1)
{
}

EarlyCamServerSocket::EarlyCamServerSocket(
    const std::string& socketName,
    const std::unordered_set<std::string>& securityContextExceptions,
    onStartFn onStart /* = onStartFn()*/,
    onStopFn onStop /* = onStopFn()*/)
    : mSocketName(socketName)
    , mSecurityContextExceptions{securityContextExceptions}
    , mOnStart(onStart)
    , mOnStop(onStop)
    , mSocketDescriptor(-1)
    , mSockets()
    , mStopDescriptor(-1)
{
}

EarlyCamServerSocket::~EarlyCamServerSocket()
{
    if (mSocketDescriptor != -1) {
        close(mSocketDescriptor);
    }
    if (mStopDescriptor != -1) {
        close(mStopDescriptor);
    }
}

bool EarlyCamServerSocket::start(onNewConnectionFn onNewConnection,
                                 onConnectionClosedFn onConnectionClosed,
                                 onReadyReadFn onReadyRead)
{
    int rc;
    struct sockaddr_un addr;

    memset(&addr, 0, sizeof(addr));
    addr.sun_family = AF_UNIX;
    std::string path{"/early_services/dev/socket/" + mSocketName};

    if (path.size() > sizeof(addr.sun_path) - 1) {
        EarlyLogE("EarlyCamServerSocket: Failed to start socket name is too long.", errno);
        return false;
    }
    std::copy(path.begin(), path.end(), addr.sun_path);
    unlink(addr.sun_path);

    mSocketDescriptor = socket(AF_UNIX, SOCK_STREAM, 0);
    if (mSocketDescriptor < 0) {
        EarlyLogE("EarlyCamServerSocket: Can't get socket");
        return false;
    }

    rc = bind(mSocketDescriptor, (struct sockaddr*)&addr, sizeof(addr));
    if (rc < 0) {
        EarlyLogE("EarlyCamServerSocket: Can't bind socket descriptor, errno = [%d]", errno);
        return false;
    }

    chmod(addr.sun_path, 0777);

    mStopDescriptor = eventfd(0, 0);

    // set listening socket to non-blocking mode,
    // in order to be able accept all queued connections
    if (setBlockingMode(mSocketDescriptor, false) == false) {
        EarlyLogE("EarlyCamServerSocket: Can't set listening socket to non-blocking mode");
        return false;
    }
    listen(mSocketDescriptor, kBacklog);

    if (mOnStart) {
        mOnStart();
    }

    bool socketsCountChanged = true;
    while (true) {
        std::vector<struct pollfd> fds;

        fds.emplace_back(pollfd{mStopDescriptor, POLLIN, 0});
        fds.emplace_back(pollfd{mSocketDescriptor, POLLIN, 0});

        // add client sockets to the poll list
        std::transform(mSockets.begin(), mSockets.end(), std::back_inserter(fds),
                       [](const auto& i) -> pollfd {
                           return pollfd{i.first, POLLIN, 0};
                       });

        if (socketsCountChanged) {
            EarlyLogD("EarlyCamServerSocket: See %zu sockets", mSockets.size());
            socketsCountChanged = false;
        }

        const int kInfiniteTimeout = -1;
        int action = poll(fds.data(), fds.size(), kInfiniteTimeout);
        if (action == -1) {
            EarlyLogD("EarlyCamServerSocket: poll() returned -1, errno = %d", errno);
            continue;
        }
        else {
            if (fds[0].revents & POLLIN) {
                EarlyLogD("EarlyCamServerSocket: Stop request received");
                break;
            }
            if (fds[1].revents & POLLIN) {
                // incoming connections
                int client_socketd = -1;
                do {
                    client_socketd = accept(mSocketDescriptor, nullptr, nullptr);
                    if (client_socketd != -1) {
                        // Socket descriptor returned by accept inherited the non-blocking mode.
                        // Put it back to blocking mode to keep legacy behavior(EarlyCamSocket::read
                        // method implements blocking read). NOTE: In fact, sockets created by
                        // EarlyCamServerSocket should not need blocking read and the existance of
                        // the blocking read method should be revised. Probably there is a need of
                        // splitting the current Socket functionality into two classes - a socket
                        // created by the EarlyCamServerSocket and another socket class where the
                        // client code sets the blocking mode.

                        const std::string securityContext = getPeerSecurityContext(client_socketd);

                        if (securityContext.empty()) {
                            close(client_socketd);
                            continue;
                        }

                        if (!mSecurityContextExceptions.count(securityContext) &&
                            mSecurityContexts.count(securityContext)) {
                            EarlyLogE("EarlyCamServerSocket: Security context for socket %d "
                                      "is already present '%s'",
                                      client_socketd, securityContext.c_str());
                            close(client_socketd);
                            continue;
                        }

                        if (setBlockingMode(client_socketd, true) == false) {
                            EarlyLogD("EarlyCamServerSocket: Can't set socket %d to blocking mode",
                                      client_socketd);
                            close(client_socketd);
                            continue;
                        }

                        EarlyLogD("EarlyCamServerSocket: Accepted new socket - %d, "
                                  "security_context - '%s'",
                                  client_socketd, securityContext.c_str());

                        mSecurityContexts.insert(securityContext);
                        mSockets.insert(
                            std::make_pair(client_socketd, new EarlyCamSocket(client_socketd)));

                        if (onNewConnection) {
                            onNewConnection(mSockets.at(client_socketd));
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
                        EarlyLogD("Closing connection with %d, security context - '%s'.", (*i).fd,
                                  securityContext.c_str());
                        auto s = mSockets.at((*i).fd);
                        if (onConnectionClosed) {
                            onConnectionClosed(s);
                        }
                        mSockets.erase((*i).fd);
                        mSecurityContexts.erase(securityContext);
                        socketsCountChanged = true;
                    }
                    else {
                        auto s = mSockets.at((*i).fd);
                        if (onReadyRead) {
                            onReadyRead(s);
                        }
                    }
                }
            }
        }
    }

    if (mOnStop) {
        mOnStop();
    }

    return true;
}

void EarlyCamServerSocket::stop()
{
    uint64_t stopFlag = 1;
    (void)write(mStopDescriptor, &stopFlag, sizeof(uint64_t));
}

void EarlyCamServerSocket::setStartCallback(onStartFn startCallback)
{
    if (!mOnStart)
        mOnStart = startCallback;
}

void EarlyCamServerSocket::setStopCallback(onStopFn stopCallback)
{
    if (!mOnStop)
        mOnStop = stopCallback;
}

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
