/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SocketClient.h"

#include <VimConstants.h>

#include "libVehicleInfoLog.h"

#include <poll.h>
#include <sys/eventfd.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace common;

SocketClient::SocketClient(Socket& transceiver, MessageReceiver& messageProcessor)
    : mTranceiver{transceiver}
    , mMessageProcessor{messageProcessor}
{
}

SocketClient::~SocketClient()
{
    stop();
    if (mThread.joinable()) {
        mThread.join();
    }
    close(mStopFd);
}

void SocketClient::start()
{
    if (mTranceiver.connect(common::VIM_SOCKET_FILE)) {
        mStopFd = eventfd(0, 0);
        // LCOV_EXCL_START - hard to simulate in unit tests.
        if (mStopFd != -1) {
            mThread = std::thread(&SocketClient::threadProc, this);
        }
        // LCOV_EXCL_STOP
    }
    else {
        MLOGE(LogFuncId::VIL, LogId::SocketClient_start_cantConnectToSocket,
              common::VIM_SOCKET_FILE.c_str());
    }
}

void SocketClient::stop()
{
    if (mStopFd != -1) {
        uint64_t stopFlag = 1;
        int bytes_written = ::write(mStopFd, &stopFlag, sizeof(uint64_t));
        (void)bytes_written;
    }
    mTranceiver.disconnect();
}

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test due to
// multithreading.
void SocketClient::threadProc()
{
    MLOGI(LogFuncId::VIL, LogId::SocketClient_threadProc_start);
    const int kNumberOfDescriptors = 2;
    const int kInfiniteTimeout = -1;

    struct pollfd fds[kNumberOfDescriptors];
    fds[0].fd = mTranceiver.getFileDescriptor();
    fds[0].events = POLLIN;

    fds[1].fd = mStopFd;
    fds[1].events = POLLIN;

    while (true) {
        int action = poll(fds, kNumberOfDescriptors, kInfiniteTimeout);
        if (action == -1) {
            continue;
        }

        if (fds[0].revents & POLLIN) {
            onIncomingDataReady();
        }

        if (fds[1].revents & POLLIN) {
            // stop request
            break;
        }
    }
    MLOGI(LogFuncId::VIL, LogId::SocketClient_threadProc_stop);
}

void SocketClient::onIncomingDataReady()
{
    auto messages = mParser.parse(mTranceiver.readAll());
    for (const auto& mes : messages) {
        mMessageProcessor.onReadyRead(mes.type(), mes.data());
    }
}
// LCOV_EXCL_STOP

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
