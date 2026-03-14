/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GPIODevice.h"
#include "LargeDataTransDaemonLogs.h"
#include "Log.h"

#include <poll.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::FunctionID;
using daemon::LogID;

GPIODevice::Result GPIODevice::read(uint8_t* data, const std::chrono::milliseconds&)
{
    Result result = Result::Error;
    if (pread(m_fd, data, sizeof(*data), 0) > 0) {
        MLOGD(FunctionID::largedatatrans_daemon, LogID::GPIOReadResult, *data);
        result = Result::Success;
    }
    return result;
}

GPIODevice::Result GPIODevice::poll(const std::chrono::milliseconds& timeout)
{
    Result result = Result::Error;
    pollfd pollFd;
    pollFd.fd = m_fd;
    pollFd.events = POLLPRI;
    pollFd.revents = 0;
    int count = ::poll(&pollFd, 1, timeout.count());
    MLOGD(FunctionID::largedatatrans_daemon, LogID::GPIOPollResult, count);
    if (count > 0) {
        if (pollFd.revents & POLLPRI) {
            result = Result::Success;
        }
    }
    else if (count == 0) {
        result = Result::Timeout;
    }
    else {
        result = Result::Error;
    }
    return result;
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
