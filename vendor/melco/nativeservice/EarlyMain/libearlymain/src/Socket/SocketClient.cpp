/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "SocketClient.h"

#include <EarlyLog.h>
#include <LogConstants.h>
#include <poll.h>
#include <sys/eventfd.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

SocketClient::SocketClient(Socket& socket,
                           IEventReceiver& eventReceiver,
                           onConnectionLost_t onConnectionLost)
    : mSocket{socket}
    , mEventReceiver{eventReceiver}
    , mOnConnectionLost(onConnectionLost)
{
}

SocketClient::~SocketClient() { stop(); }

void SocketClient::start()
{
    if (mSocket.valid()) {
        common::EarlyLogI(EARLYMAIN_TAG, "SocketClient: listening started, socket ID - '%d'",
                          mSocket.getFileDescriptor());
        mStopFd = eventfd(0, 0);
        mThread = std::thread(&SocketClient::listenLoop, this);
    }
    else {
        common::EarlyLogW(EARLYMAIN_TAG, "SocketClient: can't start listening, invalid socket");
    }
}

void SocketClient::stop()
{
    if (mStopFd != -1) {
        uint64_t stopFlag = 1;
        const auto br = ::write(mStopFd, &stopFlag, sizeof(uint64_t));
        (void)br;
    }
    mSocket.stopReconnect();
    mSocket.disconnect();

    if (mThread.joinable()) {
        mThread.join();
    }
}

void SocketClient::listenLoop()
{
    const int kNumberOfDescriptors = 2;
    const int kInfiniteTimeout = -1;

    struct pollfd fds[kNumberOfDescriptors];
    fds[0].fd = mSocket.getFileDescriptor();
    fds[0].events = POLLIN;

    fds[1].fd = mStopFd;
    fds[1].events = POLLIN;

    while (true) {
        int action = poll(fds, kNumberOfDescriptors, kInfiniteTimeout);
        if (action == -1) {
            continue;
        }

        if (fds[0].revents & POLLIN) {
            if (!onDataReady()) {
                common::EarlyLogW(EARLYMAIN_TAG, "SocketClient: connection lost.");
                if (mOnConnectionLost) {
                    mOnConnectionLost();
                }
            }
        }

        if (fds[1].revents & POLLIN) {
            // stop request
            break;
        }
    }
}

bool SocketClient::onDataReady()
{
    bool isSuccess = false;
    const auto data = mSocket.readAll();
    if (!data.empty()) {
        isSuccess = true;
        auto messages = mParser.parse(data);
        for (const auto& message : messages) {
            mEventReceiver.onEventReceived(message.type());
        }
    }

    return isSuccess;
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
