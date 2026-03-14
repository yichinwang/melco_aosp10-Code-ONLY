/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayModeNotifier.h"
#include "CpuCommands.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraDisplayModeNotifier::CameraDisplayModeNotifier(
    ICpuComClient& cpuComClient,
    ITgwCameraDispStatChecker& trgLockOutPopUpSubscription)
    : mCpuComClient{cpuComClient}
    , mTrgLockOutPopUpSubscription{trgLockOutPopUpSubscription}
{
}

bool CameraDisplayModeNotifier::notifyCameraDisplayMode(
    const std::vector<uint8_t>& displayStatus) const
{
    bool status = mCpuComClient.sendCommand(CAMERA_DISPLAY_MODE_NOTIFICATION, displayStatus);
    if (!status) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraDisplayModeNotifier_notifyCameraDisplayMode_errorSentCommand,
              convertCpuCommand(CAMERA_DISPLAY_MODE_NOTIFICATION));
    }
    else {
        if (displayStatus.front() ==
            static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA)) {
            mTrgLockOutPopUpSubscription.onTgwCameraDispStatChange();
        }
    }
    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
