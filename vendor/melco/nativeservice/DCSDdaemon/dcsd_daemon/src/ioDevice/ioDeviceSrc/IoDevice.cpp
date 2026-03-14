/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IoDevice.h"
#include <fcntl.h>
#include <sys/ioctl.h>
#include <sys/stat.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

int IoDevice::open(const char* path, const int flags) { return ::open(path, flags); }

int IoDevice::close(const int fd) { return ::close(fd); }

long IoDevice::lseek(const int fd, const long offset, const int whence)
{
    return ::lseek(fd, offset, whence);
}

long IoDevice::read(const int fd, void* buf, const unsigned long count)
{
    return ::read(fd, buf, count);
}

long IoDevice::write(const int fd, const void* buf, const unsigned long count)
{
    return ::write(fd, buf, count);
}

int IoDevice::poll(struct pollfd* fds, const nfds_t nfds, const int timeout)
{
    return ::poll(fds, nfds, timeout);
}

int IoDevice::ioctl(const int fd, const unsigned long request, void* data)
{
    return ::ioctl(fd, request, data);
}

int IoDevice::ioctl(const int fd, const unsigned long request) { return ::ioctl(fd, request); }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
