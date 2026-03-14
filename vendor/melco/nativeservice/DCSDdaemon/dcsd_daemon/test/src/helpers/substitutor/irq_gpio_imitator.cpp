/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "irq_gpio_imitator.h"
#include "common.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

IrqGpioDeviceImitator::IrqGpioDeviceImitator()
    : ISubstituteFile(GPIO_DEVICE_NAME_DIRECTION, GPIO_DEVICE_FD)
    , writeRet_(0)
{
}

void IrqGpioDeviceImitator::setWriteRet(ssize_t retVal) { writeRet_ = retVal; }

ssize_t IrqGpioDeviceImitator::read(int, void*, size_t __n) { return static_cast<ssize_t>(__n); }

ssize_t IrqGpioDeviceImitator::write(int, const void*, size_t __n)
{
    return writeRet_ != 0 ? writeRet_ : static_cast<ssize_t>(__n);
}

int IrqGpioDeviceImitator::ioctl(int, unsigned long, va_list) { return 1; }

IrqGpioEdgeDeviceImitator::IrqGpioEdgeDeviceImitator()
    : ISubstituteFile(GPIO_DEVICE_NAME_EDGE, GPIO_DEVICE_EDGE_FD)
{
}

ssize_t IrqGpioEdgeDeviceImitator::read(int, void*, size_t __n)
{
    return static_cast<ssize_t>(__n);
}

ssize_t IrqGpioEdgeDeviceImitator::write(int, const void*, size_t __n)
{
    return static_cast<ssize_t>(__n);
}

int IrqGpioEdgeDeviceImitator::ioctl(int, unsigned long, va_list) { return 1; }

IrqGpioValueDeviceImitator::IrqGpioValueDeviceImitator(ISubstituteFile::OnEvent onRead)
    : ISubstituteFile(GPIO_DEVICE_NAME_VALUE, GPIO_DEVICE_VALUE_FD)
{
    onRead_ = onRead;
}

ssize_t IrqGpioValueDeviceImitator::read(int, void* __buf, size_t __n)
{
    if (onRead_ != nullptr) {
        reason_ = SubstituteQueue::read;
        onRead_(reason_);
    }
    if (!getQueue(SubstituteQueue::read)->empty()) {
        auto rd = getQueue(SubstituteQueue::read)->front();
        reinterpret_cast<unsigned char*>(__buf)[0] = rd[0];
        getQueue(SubstituteQueue::read)->pop();
    }
    else {
        reinterpret_cast<unsigned char*>(__buf)[0] = 0;
    }

    return static_cast<ssize_t>(__n);
}

ssize_t IrqGpioValueDeviceImitator::write(int, const void*, size_t __n)
{
    return static_cast<ssize_t>(__n);
}

int IrqGpioValueDeviceImitator::ioctl(int, unsigned long, va_list) { return 1; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
