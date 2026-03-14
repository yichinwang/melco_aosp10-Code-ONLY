/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IonDevice.h"

#include "LogConstants.h"
#include <fcntl.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include <libdrm_macros.h>
#include <linux/ion.h>
#include <linux/msm_ion.h>

#include <sys/ioctl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

IonDevice::IonDevice(const char* _path)
    : mPath(_path)
{
}

bool IonDevice::openDevice()
{
    bool result = true;
    if (!LinuxDeviceBase::Open(mPath, O_RDWR | O_DSYNC)) {
        result = false;
        EarlyLogW("IonDevice::Init: Failed to open ion_device");
    }
    return result;
}

bool IonDevice::freeDevice()
{
    bool result = true;

    if (!LinuxDeviceBase::Close()) {
        result = false;
        EarlyLogW("IonDevice::Init: Failed to close ion_device");
    }
    return result;
}

int IonDevice::AllocateMemoryBuffer(size_t bufferSize)
{
    struct ion_allocation_data ionAllocData;
    int ret = 0;
    int ionMapFD = -1;

    do {
        if (getDescriptor() < 0) {
            break;
        }

        memset(&ionAllocData, 0, sizeof(ionAllocData));
        ionAllocData.len = bufferSize;
        ionAllocData.heap_id_mask = ION_HEAP(ION_SYSTEM_HEAP_ID);
        ionAllocData.flags = 0;

        ret = LinuxDeviceBase::Ioctl(ION_IOC_ALLOC, &ionAllocData);
        if (ret) {
            EarlyLogW("IonDevice: failed to allocate memory from ion: %d", ret);
            break;
        }

        ionMapFD = ionAllocData.fd;
    } while (false);

    return ionMapFD;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
