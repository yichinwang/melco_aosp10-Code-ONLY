/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMPlaneConfig.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

DRMPlaneConfig::DRMPlaneConfig(uint32_t planeId)
    : DRMConfigBase{planeId}
{
}

void DRMPlaneConfig::updateDRMProperties(const drmModeAtomicReqPtr atomicRec)
{
    // This operations always return error, so skipped to check. Important is to check
    // drmModeAtomicCommit general result

    for (const auto& pair : mProperties) {
        if (pair.first.compare("FB_ID")) {  // skip this one
            drmModeAtomicAddProperty(atomicRec, mId, pair.second.mId, pair.second.mValue);
        }
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
