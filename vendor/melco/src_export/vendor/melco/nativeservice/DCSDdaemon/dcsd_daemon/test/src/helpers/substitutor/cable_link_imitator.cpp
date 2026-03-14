/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "cable_link_imitator.h"
#include "isubstitutefile.h"
#include <chrono>
#include <iostream>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

CableLinkImitator::CableLinkImitator(OnEvent onRead)
    : ISubstituteFile(SYSFS_SER_LINK_DET_PATH, LINK_DEVICE_FD)
    , cable_link_read_(false)
    , close_(false)
    , readSize_(0)
{
    onRead_ = onRead;
}

void CableLinkImitator::setReadSize(ssize_t size) { readSize_ = size; }

ssize_t CableLinkImitator::read(int, void* __buf, size_t __n)
{
    std::unique_lock<std::mutex> lk(cable_link_mutex_);
    cable_link_var_.wait(lk, [&]() { return cable_link_read_ | close_; });

    uint8_t call = 0;
    cable_link_read_ = false;
    if (!getQueue(SubstituteQueue::read)->empty()) {
        auto rd = getQueue(SubstituteQueue::read)->front();
        reinterpret_cast<unsigned char*>(__buf)[0] = rd[0];
        getQueue(SubstituteQueue::read)->pop();
        call = rd[0];
    }
    else {
        reinterpret_cast<unsigned char*>(__buf)[0] = '1';
    }

    if (onRead_ != nullptr) {
        onRead_(call);
    }

    if (close_) {
        close_ = false;
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
        setRead();
        setRead();
        setRead();
        setRead();
    }

    return readSize_ != 0 ? readSize_ : static_cast<ssize_t>(__n);
}

void CableLinkImitator::setRead()
{
    getQueue(SubstituteQueue::read)->push({'1'});
    cable_link_read_ = true;
    cable_link_var_.notify_all();
}

void CableLinkImitator::terminate()
{
    close_ = true;
    cable_link_var_.notify_all();
}

ssize_t CableLinkImitator::write(int, const void*, size_t __n) { return static_cast<ssize_t>(__n); }
int CableLinkImitator::ioctl(int, unsigned long, va_list) { return 1; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
