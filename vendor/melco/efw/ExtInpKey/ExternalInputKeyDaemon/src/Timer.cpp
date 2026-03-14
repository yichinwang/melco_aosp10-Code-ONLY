/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Timer.h"
#include <sys/timerfd.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

Timer::Timer()
    : mFd(timerfd_create(CLOCK_MONOTONIC, TFD_NONBLOCK))
{
}

Timer::Timer(std::chrono::milliseconds timeout)
    : Timer()
{
    start(timeout);
}

Timer::Timer(Timer&& that)
    : mFd(-1)
{
    std::swap(mFd, that.mFd);
}

Timer::~Timer()
{
    if (valid()) {
        close(mFd);
    }
}

Timer& Timer::operator=(Timer that)
{
    std::swap(mFd, that.mFd);
    return *this;
}

int Timer::getFileDescriptor() const { return mFd; }

bool Timer::valid() const { return mFd != -1; }

Timer::operator bool() const { return valid(); }

void Timer::start(std::chrono::milliseconds timeout)
{
    using namespace std::chrono;
    auto sec = duration_cast<seconds>(timeout);
    auto nsec = duration_cast<nanoseconds>(timeout) - duration_cast<nanoseconds>(sec);

    itimerspec value;
    value.it_value.tv_sec = sec.count();
    value.it_value.tv_nsec = nsec.count();
    value.it_interval.tv_sec = 0;
    value.it_interval.tv_nsec = 0;
    timerfd_settime(mFd, 0, &value, nullptr);
}

void Timer::stop()
{
    itimerspec value{{0, 0}, {0, 0}};
    timerfd_settime(mFd, 0, &value, nullptr);
}

bool Timer::isExpired() const
{
    uint64_t value = 0;
    return read(mFd, &value, sizeof(value)) != -1;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
