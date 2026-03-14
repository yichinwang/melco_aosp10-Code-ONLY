#include "MultiCameraControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

MultiCameraControl::MultiCameraControl(ICameraSwitchControl& cameraSwitchController)
    : mCameraSwitchController{cameraSwitchController}
{
}

bool MultiCameraControl::enable(CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::MultiCameraControl_enable_mode, static_cast<uint8_t>(mode));

    for (auto it = mActorsList.begin(); it != mActorsList.end(); it++) {
        if (it->first == ECameraTarget::MainCam)
            continue;

        std::shared_ptr<ICameraActorProvider> cameraActorProviderItem = it->second;
        if (cameraActorProviderItem) {
            std::shared_ptr<ICameraActor> cameraActorItem =
                cameraActorProviderItem->getCameraActor(mode);

            if (cameraActorItem)
                cameraActorItem->enable();
        }
    }

    auto mainCamIt = mActorsList.find(ECameraTarget::MainCam);
    if (mainCamIt != mActorsList.end()) {
        std::shared_ptr<ICameraActorProvider> mainCameraActorProviderItem = mainCamIt->second;
        if (mainCameraActorProviderItem) {
            std::shared_ptr<ICameraActor> mainCameraActorItem =
                mainCameraActorProviderItem->getCameraActor(mode);
            if (mainCameraActorItem)
                mainCameraActorItem->enable();
        }
    }

    return res;
}

bool MultiCameraControl::disable(CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::MultiCameraControl_disable_mode, static_cast<uint8_t>(mode));

    for (auto it = mActorsList.begin(); it != mActorsList.end(); it++) {
        std::shared_ptr<ICameraActorProvider> cameraActorProviderItem = it->second;
        if (cameraActorProviderItem) {
            std::shared_ptr<ICameraActor> cameraActorItem =
                cameraActorProviderItem->getCameraActor(mode);

            if (cameraActorItem)
                cameraActorItem->disable();
        }
    }

    mCameraSwitchController.resetState();

    return res;
}

bool MultiCameraControl::putCamera(ECameraTarget key, std::shared_ptr<ICameraActorProvider> unit)
{
    MLOGD(LogFuncId::NRVC, LogId::MultiCameraControl_putCamera, static_cast<int8_t>(key));

    return SwitchCameraControlBase::putCamera(key, unit);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
