/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LinuxDeviceBase.h"

#include <stdarg.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

LinuxDeviceBase::LinuxDeviceBase() { mDeviceFD = -1; }

LinuxDeviceBase::~LinuxDeviceBase()
{
    if (mDeviceFD != -1)
        SYS_CALL_CLOSE(mDeviceFD);
}

int LinuxDeviceBase::getDescriptor() const { return mDeviceFD; }

bool LinuxDeviceBase::Open(const char* __file, int __oflag, ...)
{
    bool result = true;
    va_list args;
    va_start(args, __oflag);
    mDeviceFD = SYS_CALL_OPEN(__file, __oflag, args);
    if (mDeviceFD < 0)
        result = false;
    va_end(args);

    return result;
}

int LinuxDeviceBase::Close()
{
    bool result = true;
    if (mDeviceFD != -1) {
        if (SYS_CALL_CLOSE(mDeviceFD) < 0) {
            result = false;
        }
    }
    mDeviceFD = -1;
    return result;
}

int LinuxDeviceBase::Access(const char* __name, int __type)
{
    return SYS_CALL_ACCESS(__name, __type);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
