/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChatteringCameraControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
ChatteringCameraControl::ChatteringCameraControl(ICameraSwitchControl& cameraSwitchController)
    : mCameraSwitchController{cameraSwitchController}
{
}

bool ChatteringCameraControl::enable(CameraMode mode)
{
    bool res = true;

    MLOGD(LogFuncId::NRVC, LogId::ChatteringCameraControl_enable_mode, static_cast<uint8_t>(mode));

    auto it = mActorsList.find(ECameraTarget::MainCam);
    if (it != mActorsList.end()) {
        auto cameraUnit = it->second;
        if (cameraUnit) {
            std::shared_ptr<ICameraActor> cameraActorItem = cameraUnit->getCameraActor(mode);
            if (cameraActorItem) {
                res = cameraActorItem->enable();
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::ChatteringCameraControl_enable_cant_find_camera_actor,
                      static_cast<uint8_t>(mode), static_cast<int32_t>(ECameraTarget::MainCam));
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ChatteringCameraControl_enable_camera_unit_is_nullptr,
                  static_cast<int32_t>(ECameraTarget::MainCam));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ChatteringCameraControl_enable_cant_find_camera_unit,
              static_cast<int32_t>(ECameraTarget::MainCam));
    }

    return res;
}

bool ChatteringCameraControl::disable(CameraMode mode)
{
    MLOGD(LogFuncId::NRVC, LogId::ChatteringCameraControl_disable_mode, static_cast<uint8_t>(mode));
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
                MLOGW(LogFuncId::NRVC,
                      LogId::ChatteringCameraControl_disable_cant_find_camera_actor,
                      static_cast<uint8_t>(mode), static_cast<int32_t>(ECameraTarget::MainCam));
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ChatteringCameraControl_disable_camera_unit_is_nullptr,
                  static_cast<int32_t>(ECameraTarget::MainCam));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ChatteringCameraControl_disable_cant_find_camera_unit,
              static_cast<int32_t>(ECameraTarget::MainCam));
    }

    if (res) {
        disableSubCameras();
        mCameraSwitchController.resetState();
    }

    return res;
}

bool ChatteringCameraControl::disableSubCameras()
{
    bool res = false;
    auto lower_it = mActorsList.lower_bound(ECameraTarget::OptionCam1);
    auto upper_it = mActorsList.upper_bound(ECameraTarget::OptionCam2);

    for (auto it = lower_it; it != mActorsList.end() && it != upper_it; it++) {
        std::shared_ptr<ICameraActorProvider> cameraActorProviderItem = it->second;
        if (cameraActorProviderItem) {
            // We should manually disable optional cameras, because optional camera are stay in the
            // manual state when chattering mode is enable for main camera. After 10 sec we should
            // disable all cameras
            std::shared_ptr<ICameraActor> cameraActorItem =
                cameraActorProviderItem->getCameraActor(CameraMode::MANUAL);

            if (cameraActorItem) {
                cameraActorItem->disable();
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::ChatteringCameraControl_disableSubCameras_cant_find_camera_actor,
                      static_cast<uint8_t>(CameraMode::MANUAL), static_cast<int32_t>(it->first));
            }
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::ChatteringCameraControl_disableSubCameras_cant_find_actor_provider,
                  static_cast<int32_t>(it->first));
        }
    }

    return res;
}

bool ChatteringCameraControl::putCamera(ECameraTarget key,
                                        std::shared_ptr<ICameraActorProvider> unit)
{
    MLOGD(LogFuncId::NRVC, LogId::ChatteringCameraControl_putCamera, static_cast<int32_t>(key));

    return SwitchCameraControlBase::putCamera(key, unit);
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
