/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IODevice.h"

#include <fcntl.h>
#include <poll.h>
#include <unistd.h>

#include <array>
#include <cassert>
#include <cerrno>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

namespace {
const int kInvalidFileDescriptor = -1;
}

const std::chrono::milliseconds IODevice::kTimeoutImmediate{0};
const std::chrono::milliseconds IODevice::kTimeoutInfinite{-1};

IODevice::IODevice(std::string deviceName, std::function<bool(int)> configure)
    : m_deviceName(std::move(deviceName))
    , m_configure(std::move(configure))
    , m_fd(kInvalidFileDescriptor)
{
}

IODevice::IODevice()
    : m_deviceName()
    , m_configure()
    , m_fd(kInvalidFileDescriptor)
{
}

IODevice::~IODevice() { close(); }

IODevice::IODevice(IODevice&& other)
    : IODevice()
{
    swap(*this, other);
}

IODevice& IODevice::operator=(IODevice&& other)
{
    swap(*this, other);
    return *this;
}

bool IODevice::open(OpenMode mode)
{
    assert(m_fd == kInvalidFileDescriptor);
    bool result = false;
    int flags = O_NONBLOCK | O_NOCTTY;
    switch (mode) {
    case OpenMode::ReadOnly:
        flags |= O_RDONLY;
        break;
    case OpenMode::WriteOnly:
        flags |= O_WRONLY;
        break;
    case OpenMode::ReadWrite:
        flags |= O_RDWR;
        break;
    default:
        assert(false);
        break;
    }
    m_fd = ::open(m_deviceName.c_str(), flags);
    if (m_fd >= 0) {
        result = m_configure ? m_configure(m_fd) : true;
    }
    return result;
}

void IODevice::close()
{
    if (m_fd != kInvalidFileDescriptor) {
        ::close(m_fd);
        m_fd = kInvalidFileDescriptor;
    }
}

std::pair<IODevice::Result, int32_t> IODevice::seek(int32_t offset, Whence whence)
{
    off_t v = lseek(m_fd, offset, static_cast<int>(whence));
    return std::make_pair((v == -1) ? Result::Error : Result::Success, v);
}

IODevice::Result IODevice::read(uint8_t* data,
                                const std::chrono::milliseconds& timeout,
                                Events events)
{
    Result result = Result::Success;
    if (timeout != kTimeoutImmediate) {
        result = poll(timeout, events);
    }
    if (result == Result::Success) {
        uint8_t b = 0;
        int bytesRead = ::read(m_fd, &b, sizeof(uint8_t));
        if (bytesRead > 0) {
            *data = b;
        }
        else if (bytesRead == 0) {
            result = Result::Timeout;
        }
        else {
            result = (errno == EAGAIN) ? Result::Timeout : Result::Error;
        }
    }
    return result;
}

IODevice::Result IODevice::read(uint8_t* data, const std::chrono::milliseconds& timeout)
{
    return read(data, timeout, Events::PollIn);
}

IODevice::Result IODevice::readMulti(uint8_t* data,
                                     size_t size,
                                     const std::chrono::milliseconds& timeout)
{
    Result result = Result::Success;
    size_t bytesRead = 0;

    while (bytesRead < size) {
        auto ret = read(data + bytesRead, size - bytesRead, timeout);

        result = std::get<0>(ret);

        if (result == Result::Success) {
            bytesRead += std::get<1>(ret);
        }
        else {
            break;
        }
    }
    return result;
}

std::pair<IODevice::Result, std::size_t> IODevice::read(uint8_t* data,
                                                        std::size_t size,
                                                        const std::chrono::milliseconds& timeout,
                                                        Events events)
{
    Result result = Result::Success;
    ssize_t bytesRead = 0;
    if (timeout != kTimeoutImmediate) {
        result = poll(timeout, events);
    }
    if (result == Result::Success) {
        bytesRead = ::read(m_fd, data, size);
        if (bytesRead > 0) {
            result = Result::Success;
        }
        else if (bytesRead == 0) {
            result = Result::Timeout;
        }
        else {
            result = (errno == EAGAIN) ? Result::Timeout : Result::Error;
        }
    }
    return std::make_pair(result, bytesRead);
}

std::pair<IODevice::Result, std::size_t> IODevice::read(uint8_t* data,
                                                        std::size_t size,
                                                        const std::chrono::milliseconds& timeout)
{
    return read(data, size, timeout, Events::PollIn);
}

std::pair<IODevice::Result, std::size_t> IODevice::write(uint8_t data)
{
    return write(&data, sizeof(uint8_t));
}

std::pair<IODevice::Result, std::size_t> IODevice::write(uint8_t* data, std::size_t size)
{
    Result result = Result::Error;
    ssize_t bytesWritten = 0;
    while (bytesWritten < static_cast<ssize_t>(size)) {
        ssize_t r = ::write(m_fd, data + bytesWritten, size - bytesWritten);
        if (r == -1) {
            result = Result::Error;
            break;
        }
        else {
            bytesWritten += r;
            result = Result::Success;
        }
    }
    return std::make_pair(result, bytesWritten);
}

IODevice::Result IODevice::poll(const std::chrono::milliseconds& timeout, Events events)
{
    const short pollEvents = static_cast<short>(events);
    Result result = Result::Error;
    std::array<struct pollfd, 1> fds;
    fds[0].fd = m_fd;
    fds[0].events = pollEvents;
    fds[0].revents = 0;
    int count = ::poll(fds.data(), fds.size(), timeout.count());
    if (count > 0) {
        if (fds[0].revents & pollEvents) {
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

IODevice::Result IODevice::poll(const std::chrono::milliseconds& timeout)
{
    return poll(timeout, Events::PollIn);
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
