/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PollController.h"

#include "IPollEventHandler.h"

#include "TmdLog.h"

#include <IExecutor.h>

#include <errno.h>
#include <sys/epoll.h>
#include <sys/eventfd.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

PollController::PollController(common::IExecutor& executor, IPollEventHandler& pollEventHandler)
    : mExecutor{executor}
    , mPollEventHandler{pollEventHandler}
{
    mEpollFd = epoll_create1(0);
}

PollController::~PollController()
{
    stop();
    close(mEpollFd);
}

void PollController::addFd(int fd)
{
    epoll_event event{
        .events = EPOLLIN,
        .data.fd = fd,
    };

    if (epoll_ctl(mEpollFd, EPOLL_CTL_ADD, fd, &event)) {
        MLOGW(FuncId::TMD_ID, LogId::PollController_failedToAddFd, errno);
    }
}

void PollController::removeFd(int fd)
{
    if (epoll_ctl(mEpollFd, EPOLL_CTL_DEL, fd, nullptr)) {
        MLOGW(FuncId::TMD_ID, LogId::PollController_failedToDeleteFd, errno);
    }
}

void PollController::start()
{
    mStopFd = eventfd(0, 0);
    addFd(mStopFd);
    mFuture = mExecutor.execute(std::bind(&PollController::mainloop, this));
}

void PollController::mainloop()
{
    constexpr auto MAX_EVENTS = 32;
    epoll_event events[MAX_EVENTS];

    int eventCount = 0;
    bool running = true;

    while (running) {
        eventCount = epoll_wait(mEpollFd, events, MAX_EVENTS, -1);

        if (eventCount > 0) {
            std::vector<int> fds;

            for (int i = 0; i < eventCount; ++i) {
                if (events[i].data.fd == mStopFd) {
                    MLOGW(FuncId::TMD_ID, LogId::PollController_stopPolling);
                    running = false;
                }
                else {
                    fds.emplace_back(events[i].data.fd);
                }
            }

            if (!fds.empty()) {
                mPollEventHandler.onPollEvent(fds);
            }
        }
    }

    close(mStopFd);
}

void PollController::stop()
{
    const uint64_t stopFlag = 1;
    write(mStopFd, &stopFlag, sizeof(stopFlag));
    // block the client in order to prevent any interaction with registered
    // file descriptors until polling is completely stopped
    if (mFuture.valid()) {
        mFuture.wait();
    }
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
