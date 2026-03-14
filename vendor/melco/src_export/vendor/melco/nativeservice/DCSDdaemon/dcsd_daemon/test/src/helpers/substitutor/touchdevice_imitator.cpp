/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "touchdevice_imitator.h"
#include "common.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

TouchDeviceImitator::TouchDeviceImitator()
    : ISubstituteFile(TOUCH_DEVICE_NAME, TOUCH_DEVICE_FD)
{
}

const std::vector<input_event>& TouchDeviceImitator::getEvents() const { return events_; }

const std::vector<uinput_user_dev>& TouchDeviceImitator::getUserDefs() const { return user_def_; }

void TouchDeviceImitator::clearEvents() { events_.clear(); }

void TouchDeviceImitator::clearUserDefs() { user_def_.clear(); }

ssize_t TouchDeviceImitator::read(int, void*, size_t __n) { return static_cast<ssize_t>(__n); }

ssize_t TouchDeviceImitator::write(int, const void* __buf, size_t __n)
{
    if (__n == sizeof(input_event)) {
        auto p = reinterpret_cast<const input_event*>(__buf);
        input_event ev = *p;
        events_.push_back(ev);
    }
    else if (__n == sizeof(uinput_user_dev)) {
        auto value = *(reinterpret_cast<const uinput_user_dev*>(__buf));
        user_def_.push_back(value);
    }

    ssize_t returnVal = __n;
    auto queue_wr = getQueue(SubstituteQueue::write);
    if (!queue_wr->empty()) {
        std::vector<uint8_t> item = queue_wr->front();
        returnVal = *reinterpret_cast<ssize_t*>(item.data());
        queue_wr->pop();
    }
    return returnVal;
}

int TouchDeviceImitator::ioctl(int, unsigned long, va_list)
{
    int returnVal = 1;
    auto queue_io = getQueue(SubstituteQueue::ioctl);
    if (!queue_io->empty()) {
        std::vector<uint8_t> item = queue_io->front();
        returnVal = *reinterpret_cast<int*>(item.data());
        queue_io->pop();
    }
    return returnVal;
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
