#include "ManualActivateCameraControl.h"
#include "Camera/ECameraTarget.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ManualActivateCameraControl::ManualActivateCameraControl(
    ICameraSwitchControl& cameraSwitchController)
    : mCameraSwitchController{cameraSwitchController}
{
}

bool ManualActivateCameraControl::enable(CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::ManualActivateCameraControl_enable_mode,
          static_cast<uint8_t>(mode));

    if (mCameraSwitchController.setTargetCamera(ECameraTarget::MainCam, mode)) {
        // enable main
        res = enableModeForCamera(mode, ECameraTarget::MainCam);
    }

    // if state transition fails (abnormal case), all of camera should be disabled
    // to get a chance to recover
    if (!res) {
        MLOGD(LogFuncId::NRVC,
              LogId::ManualActivateCameraControl_failed_due_to_enableModeForCamera);
        disableSubCameras();
        mCameraSwitchController.resetState();
    }

    return res;
}

bool ManualActivateCameraControl::disable(CameraMode mode)
{
    MLOGD(LogFuncId::NRVC, LogId::ManualActivateCameraControl_disable_mode,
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

    if (res) {
        disableSubCameras();
        mCameraSwitchController.resetState();
    }

    return res;
}

bool ManualActivateCameraControl::enable(CameraMode mode, ECameraTarget camera)
{
    bool res = false;

    if (isValidSubCameraValue(camera)) {
        res = switchEnabledSubCamera(mode, camera);
    }
    else {
        res = enableModeForCamera(mode, camera);
    }
    return res;
}

bool ManualActivateCameraControl::disable(CameraMode mode, ECameraTarget camera)
{
    bool res = false;
    do {
        auto it = mActorsList.find(camera);
        if (it == mActorsList.end())
            break;

        auto cameraUnit = it->second;
        if (!cameraUnit)
            break;

        std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
        if (!cameraActorItem)
            break;

        if (!(res = cameraActorItem->disable()))
            break;
    } while (false);

    return res;
}

bool ManualActivateCameraControl::disableSubCameras()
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

bool ManualActivateCameraControl::putCamera(ECameraTarget key,
                                            std::shared_ptr<ICameraActorProvider> unit)
{
    MLOGD(LogFuncId::NRVC, LogId::ManualActivateCameraControl_putCamera, static_cast<int8_t>(key));

    return SwitchCameraControlBase::putCamera(key, unit);
}

bool ManualActivateCameraControl::switchEnabledSubCamera(CameraMode mode, ECameraTarget camera)
{
    bool res = false;
    std::shared_ptr<ICameraActor> enableActor{nullptr};
    auto lower_it = mActorsList.lower_bound(ECameraTarget::OptionCam1);
    auto upper_it = mActorsList.upper_bound(ECameraTarget::OptionCam2);

    for (auto it = lower_it; it != mActorsList.end() && it != upper_it; it++) {
        std::shared_ptr<ICameraActorProvider> cameraActorProviderItem = it->second;
        if (cameraActorProviderItem) {
            std::shared_ptr<ICameraActor> cameraActorItem =
                cameraActorProviderItem->getCameraActor(mode);

            if (cameraActorItem) {
                if (camera == it->first) {
                    enableActor = cameraActorItem;
                }
                else {
                    cameraActorItem->disable();
                }
            }
        }
    }

    if (enableActor) {
        res = enableActor->enable();
    }

    return res;
}

bool ManualActivateCameraControl::enableModeForCamera(CameraMode mode, ECameraTarget camera)
{
    bool res = false;
    auto it = mActorsList.find(camera);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem)
                res = cameraActorItem->enable();
        }
    }
    return res;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
