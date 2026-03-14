/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has system-dependency code
// that cannot be covered by unit-test

#include "SysfsNode.h"
#include "LcdStatusDaemonLog.h"

#include <sys/epoll.h>
#include <sys/eventfd.h>

#include <errno.h>
#include <fcntl.h>
#include <sys/types.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr int INVALID_FD = -1;
static constexpr int MAX_EVENTS = 1;
static struct epoll_event pollEvent[MAX_EVENTS] = {};

SysfsNode::SysfsNode(const std::string& path, size_t valueSize)
    : mNodePath{path}
    , mValueSize{valueSize}
    , mFd(INVALID_FD)
    , mEpollFd(INVALID_FD)
    , mStopFd(INVALID_FD)
{
}

SysfsNode::~SysfsNode() { epollClose(); }

bool SysfsNode::tryOpen(int flags)
{
    if (mFd == INVALID_FD) {
        mFd = ::open(mNodePath.c_str(), flags);
    }

    if (mFd == INVALID_FD) {
        MLOGW(LogId::Poller_cannotOpenFd, mNodePath.c_str(), errno, ::strerror(errno));
    }

    return INVALID_FD != mFd;
}

std::string SysfsNode::read()
{
    if (!tryOpen(O_RDONLY)) {
        return "";
    }

    char buffer[mValueSize + 1];  // reserve extra byte for null terminator
    std::string result = "";

    ::lseek(mFd, 0, SEEK_SET);
    ::memset(buffer, 0, mValueSize + 1);

    if (::read(mFd, buffer, mValueSize) != INVALID_FD) {
        result = std::string(buffer);
    } else {
        MLOGW(LogId::Poller_cannotReadBuffer, errno, ::strerror(errno));
    }

    return result;
}

void SysfsNode::epollCreate()
{
    if ((mEpollFd = ::epoll_create(MAX_EVENTS)) == INVALID_FD) {
        MLOGW(LogId::Poller_cannotCreateEpollFd, errno, ::strerror(errno));
        return;
    }

    if ((mStopFd = ::eventfd(0, 0)) == INVALID_FD) {
        MLOGW(LogId::Poller_cannotCreateEventStopFd, errno, ::strerror(errno));
        return;
    }

    if (!tryOpen(O_RDONLY)) {
        return;
    }
}

void SysfsNode::epollAdd()
{
    struct epoll_event stopFdPollEvent = {.events = EPOLLIN | EPOLLET, .data = {.fd = mStopFd}};
    struct epoll_event fdPollEvent = {.events = EPOLLIN | EPOLLET, .data = {.fd = mFd}};

    if (::epoll_ctl(mEpollFd, EPOLL_CTL_ADD, mStopFd, &stopFdPollEvent) == INVALID_FD) {
        MLOGW(LogId::Poller_cannotAddEpollStopFd, mStopFd, errno, ::strerror(errno));
        return;
    }

    if (::epoll_ctl(mEpollFd, EPOLL_CTL_ADD, mFd, &fdPollEvent) == INVALID_FD) {
        MLOGW(Poller_cannotAddEpollFd, mFd, errno, ::strerror(errno));
        return;
    }
}

bool SysfsNode::epollWait()
{
    if (::epoll_wait(mEpollFd, pollEvent, MAX_EVENTS, -1) == INVALID_FD) {
        MLOGW(LogId::Poller_cannotWaitEpollFd, errno, ::strerror(errno));
        return false;
    }

    int fd = pollEvent[0].data.fd;
    return fd == mFd;
}

void SysfsNode::epollClose()
{
    if (mStopFd != INVALID_FD) {
        const uint8_t stopFlag = 1;
        (void)::write(mStopFd, &stopFlag, sizeof(uint8_t));
    }

    if (mFd != INVALID_FD) {
        ::close(mFd);
    }

    if (mEpollFd != INVALID_FD) {
        ::close(mEpollFd);
    }

    if (mStopFd != INVALID_FD) {
        ::close(mStopFd);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
