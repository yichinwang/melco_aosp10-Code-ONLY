/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutoActivateCameraControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

AutoActivateCameraControl::AutoActivateCameraControl(ICameraSwitchControl& cameraSwitchController,
                                                     FFC4LOCameraControl& ffcControl)
    : mCameraSwitchController{cameraSwitchController}
    , mFFCControl{ffcControl}
{
}

bool AutoActivateCameraControl::enable(CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::AutoActivateCameraControl_enable_mode,
          static_cast<uint8_t>(mode));

    mCameraSwitchController.setTargetCamera(ECameraTarget::MainCam, mode);

    auto it = mActorsList.find(ECameraTarget::MainCam);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem) {
                res = cameraActorItem->enable();
            }
        }
    }

    return res;
}

bool AutoActivateCameraControl::disable(CameraMode mode)
{
    MLOGD(LogFuncId::NRVC, LogId::AutoActivateCameraControl_disable_mode,
          static_cast<uint8_t>(mode));

    bool res = true;

    auto it = mActorsList.find(ECameraTarget::MainCam);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem)
                res = cameraActorItem->disable();
        }
    }

    if (res && !mFFCControl.isFFCEnabled()) {
        disableSubCameras();
        mCameraSwitchController.resetState();
    }

    return res;
}

bool AutoActivateCameraControl::disableSubCameras()
{
    bool res = false;
    auto lower_it = mActorsList.lower_bound(ECameraTarget::OptionCam1);
    auto upper_it = mActorsList.upper_bound(ECameraTarget::OptionCam2);

    for (auto it = lower_it; it != mActorsList.end() && it != upper_it; it++) {
        std::shared_ptr<ICameraActorProvider> cameraActorProviderItem = it->second;
        if (cameraActorProviderItem) {
            std::shared_ptr<ICameraActor> cameraActorItem =
                cameraActorProviderItem->getCameraActor(CameraMode::MANUAL);

            if (cameraActorItem) {
                cameraActorItem->disable();
            }
        }
    }

    return res;
}

bool AutoActivateCameraControl::putCamera(ECameraTarget key,
                                          std::shared_ptr<ICameraActorProvider> unit)
{
    MLOGD(LogFuncId::NRVC, LogId::AutoActivateCameraControl_putCamera, static_cast<int8_t>(key));

    return SwitchCameraControlBase::putCamera(key, unit);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
