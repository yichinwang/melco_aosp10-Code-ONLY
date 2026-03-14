/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FFC4LOCameraControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool FFC4LOCameraControl::enable(CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::FFC4LOCameraControl_enable_mode, static_cast<uint8_t>(mode));

    auto it = mActorsList.find(ECameraTarget::MainCam);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem) {
                res = cameraActorItem->enable();
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraControl_enable_cant_find_camera_actor,
                      static_cast<uint8_t>(mode), static_cast<int32_t>(ECameraTarget::MainCam));
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraControl_enable_camera_unit_is_nullptr,
                  static_cast<int32_t>(ECameraTarget::MainCam));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraControl_enable_cant_find_camera_unit,
              static_cast<int32_t>(ECameraTarget::MainCam));
    }
    if (res) {
        mFFCStatus = true;
    }

    return res;
}

bool FFC4LOCameraControl::disable(CameraMode mode)
{
    MLOGD(LogFuncId::NRVC, LogId::FFC4LOCameraControl_disable_mode, static_cast<uint8_t>(mode));
    bool res = true;

    auto it = mActorsList.find(ECameraTarget::MainCam);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem) {
                res = cameraActorItem->disable();
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraControl_disable_cant_find_camera_actor,
                      static_cast<uint8_t>(mode), static_cast<int32_t>(ECameraTarget::MainCam));
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraControl_disable_camera_unit_is_nullptr,
                  static_cast<int32_t>(ECameraTarget::MainCam));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::FFC4LOCameraControl_disable_cant_find_camera_unit,
              static_cast<int32_t>(ECameraTarget::MainCam));
    }

    mFFCStatus = false;

    return res;
}

bool FFC4LOCameraControl::putCamera(ECameraTarget key, std::shared_ptr<ICameraActorProvider> unit)
{
    MLOGD(LogFuncId::NRVC, LogId::FFC4LOCameraControl_putCamera, static_cast<int32_t>(key));

    return SwitchCameraControlBase::putCamera(key, unit);
}

bool FFC4LOCameraControl::isFFCEnabled() const { return mFFCStatus; }
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
