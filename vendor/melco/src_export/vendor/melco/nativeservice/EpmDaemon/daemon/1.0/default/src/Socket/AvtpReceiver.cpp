/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvtpReceiver.h"

#include "IAvtpRawListener.h"
#include "IAvtpSocket.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

AvtpReceiver::AvtpReceiver(IAvtpSocket& socket)
    : mSocket{socket}
{
}

AvtpReceiver::~AvtpReceiver()
{
    mRunning = false;
    if (mThread.joinable()) {
        mThread.join();
    }
}

bool AvtpReceiver::start(const std::string& interfaceName)
{
    const auto success = mSocket.connect(interfaceName);
    if (success) {
        mRunning = true;
        mThread = std::thread{&AvtpReceiver::mainloop, this};
    }
    return success;
}

void AvtpReceiver::stop()
{
    mRunning = false;
    mSocket.disconnect();
    if (mThread.joinable()) {
        mThread.join();
    }
}

void AvtpReceiver::setListener(IAvtpRawListener& listener) { mListener = &listener; }

void AvtpReceiver::mainloop()
{
    std::vector<uint8_t> avtpPacket;

    MLOGI(LogId::AvtpReceiver_threadStart);
    while (mRunning.load()) {
        avtpPacket = mSocket.recv();
        mListener->onReceive(avtpPacket);
    }
    MLOGI(LogId::AvtpReceiver_threadExit);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
