/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCamSocketClient.h"
#include "LogConstants.h"

#include <errno.h>
#include <poll.h>
#include <sys/eventfd.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

EarlyCamSocketClient::EarlyCamSocketClient(Socket& socket, IEarlyCamEventReceiver& eventReceiver)
    : mSocket{socket}
    , mEventReceiver{eventReceiver}
{
}

EarlyCamSocketClient::~EarlyCamSocketClient()
{
    stop();

    if (mStopDescriptor != -1) {
        close(mStopDescriptor);
    }
}

void EarlyCamSocketClient::start()
{
    if (mSocket.valid()) {
        EarlyLogI("EarlyCamSocketClient: listening started, socket ID = [%d]",
                  mSocket.getFileDescriptor());
        mStopDescriptor = eventfd(0, 0);
        mThread = std::thread(&EarlyCamSocketClient::listenLoop, this);
    }
    else {
        EarlyLogW("EarlyCamSocketClient: can't start listening, invalid socket");
    }
}

void EarlyCamSocketClient::stop()
{
    if (mStopDescriptor != -1) {
        uint64_t stopFlag = 1;
        auto bytesWritten = ::write(mStopDescriptor, &stopFlag, sizeof(uint64_t));
        if (bytesWritten == -1) {
            EarlyLogE("EarlyCamSocketClient: can't write to stop descriptor, errno = [%d]", errno);
        }
    }
    mSocket.disconnect();

    if (mThread.joinable()) {
        mThread.join();
    }
}

void EarlyCamSocketClient::listenLoop()
{
    const int kNumberOfDescriptors = 2;
    const int kInfiniteTimeout = -1;

    struct pollfd fds[kNumberOfDescriptors];
    fds[0].fd = mSocket.getFileDescriptor();
    fds[0].events = POLLIN;

    fds[1].fd = mStopDescriptor;
    fds[1].events = POLLIN;

    while (true) {
        int action = poll(fds, kNumberOfDescriptors, kInfiniteTimeout);
        if (action == -1) {
            continue;
        }

        if (fds[0].revents & POLLIN) {
            onDataReady();
        }

        if (fds[1].revents & POLLIN) {
            // stop request
            break;
        }
    }
}

void EarlyCamSocketClient::onDataReady()
{
    auto messages = mParser.parse(mSocket.readAll());
    for (const auto& message : messages) {
        mEventReceiver.onEventReceived(message.type());
    }
}

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
