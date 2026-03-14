/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "system_methods_wrapper.h"
#include <dlfcn.h>
#include <sys/poll.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace testutils {

SystemMethodsWrapper system_methods;

SystemMethodsWrapper::SystemMethodsWrapper()
    : executor_(nullptr)
{
    wr_ = reinterpret_cast<real_write>(dlsym(RTLD_NEXT, "write"));
    rd_ = reinterpret_cast<real_read>(dlsym(RTLD_NEXT, "read"));
    op_ = reinterpret_cast<real_open>(dlsym(RTLD_NEXT, "open"));
    ioctl_ = reinterpret_cast<real_ioctl>(dlsym(RTLD_NEXT, "ioctl"));
    close_ = reinterpret_cast<real_close>(dlsym(RTLD_NEXT, "close"));
    poll_ = reinterpret_cast<real_poll>(dlsym(RTLD_NEXT, "poll"));
    gettimeofday_ = reinterpret_cast<real_gettimeofday>(dlsym(RTLD_NEXT, "gettimeofday"));
}

void SystemMethodsWrapper::set(ISysStub& stub) { executor_ = &stub; }

void SystemMethodsWrapper::reset() { executor_ = nullptr; }

ssize_t SystemMethodsWrapper::__wrap_write(int __fd, const void* __buf, size_t __n)
{
    ssize_t rz;
    if (executor_ != nullptr) {
        rz = executor_->write(__fd, __buf, __n);
    }
    else {
        rz = wr_(__fd, __buf, __n);
    }

    return rz;
}

ssize_t SystemMethodsWrapper::__wrap_read(int __fd, void* __buf, size_t __n)
{
    ssize_t rz;
    if (executor_ != nullptr) {
        rz = executor_->read(__fd, __buf, __n);
    }
    else {
        rz = rd_(__fd, __buf, __n);
    }

    return rz;
}

int SystemMethodsWrapper::__wrap_open(char const* __file, int __oflag, va_list ar)
{
    int rz;
    if (executor_ != nullptr) {
        rz = executor_->open(__file, __oflag, ar);
    }
    else {
        rz = op_(__file, __oflag, ar);
    }
    return rz;
}

int SystemMethodsWrapper::__wrap_ioctl(int __fd, unsigned long int __request, va_list ar)
{
    int rz;
    if (executor_ != nullptr) {
        rz = executor_->ioctl(__fd, __request, ar);
    }
    else {
        rz = ioctl_(__fd, __request, ar);
    }
    return rz;
}

int SystemMethodsWrapper::__wrap_close(int __fd)
{
    int rz;
    if (executor_ != nullptr) {
        rz = executor_->close(__fd);
    }
    else {
        rz = close_(__fd);
    }
    return rz;
}

int SystemMethodsWrapper::__wrap_poll(struct pollfd* pollfd, nfds_t __nfds, int __timeout)
{
    int rz;
    if (executor_ != nullptr) {
        rz = executor_->poll(pollfd, __nfds, __timeout);
    }
    else {
        rz = poll_(pollfd, __nfds, __timeout);
    }
    return rz;
}

int SystemMethodsWrapper::__wrap_gettimeofday(struct timeval* tv, struct timezone* tz)
{
    int rz;
    if (executor_ != nullptr) {
        rz = executor_->gettimeofday(tv, tz);
    }
    else {
        rz = gettimeofday_(tv, tz);
    }
    return rz;
}

extern "C" {
ssize_t __wrap_write(int __fd, const void* __buf, size_t __n)
{
    return system_methods.__wrap_write(__fd, __buf, __n);
}
int __wrap_open(char const* __file, int __oflag, ...)
{
    va_list args;
    va_start(args, __oflag);
    int rz = system_methods.__wrap_open(__file, __oflag, args);
    va_end(args);
    return rz;
}
int __wrap_ioctl(int __fd, unsigned long int __request, ...)
{
    va_list args;
    va_start(args, __request);
    int rz = system_methods.__wrap_ioctl(__fd, __request, args);
    va_end(args);
    return rz;
}

int __wrap_close(int __fd) { return system_methods.__wrap_close(__fd); }

ssize_t __wrap_read(int __fd, void* __buf, size_t __n)
{
    return system_methods.__wrap_read(__fd, __buf, __n);
}

unsigned int __wrap_sleep(unsigned int) { return 1; }

int __wrap_poll(struct pollfd* pollfd, nfds_t __nfds, int __timeout)
{
    return system_methods.__wrap_poll(pollfd, __nfds, __timeout);
}

int __wrap_gettimeofday(struct timeval* tv, struct timezone* tz)
{
    return system_methods.__wrap_gettimeofday(tv, tz);
}

}  // extern "C"

}  // namespace testutils
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
