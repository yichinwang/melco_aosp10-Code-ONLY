/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendCameraControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool SuspendCameraControl::enable(ECameraTarget camera, CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::SuspendCameraControl_enable, static_cast<uint8_t>(mode),
          static_cast<int32_t>(camera));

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

bool SuspendCameraControl::disable(ECameraTarget camera, CameraMode mode)
{
    bool res = false;

    MLOGD(LogFuncId::NRVC, LogId::SuspendCameraControl_disable, static_cast<uint8_t>(mode),
          static_cast<int32_t>(camera));

    auto it = mActorsList.find(camera);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem)
                res = cameraActorItem->disable();
        }
    }
    return res;
}

bool SuspendCameraControl::putCamera(ECameraTarget key, std::shared_ptr<ICameraActorProvider> unit)
{
    MLOGD(LogFuncId::NRVC, LogId::SuspendCameraControl_putCamera, static_cast<int8_t>(key));

    return SwitchCameraControlBase::putCamera(key, unit);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
