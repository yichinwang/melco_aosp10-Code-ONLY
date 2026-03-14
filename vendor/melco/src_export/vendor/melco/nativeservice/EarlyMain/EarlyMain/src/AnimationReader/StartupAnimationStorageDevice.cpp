/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupAnimationStorageDevice.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

StartupAnimationStorageDevice::StartupAnimationStorageDevice()
    : StorageDeviceBase{EMMC_PATH, UFS_PATH}
{
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
