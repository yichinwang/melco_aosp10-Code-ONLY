/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSystemHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraSystemHandler::CameraSystemHandler(CamType camType,
                                         ICpuComClientControl& cpuClient,
                                         ICameraBase& cameraControl,
                                         std::shared_ptr<ICameraActor> sysActor)
    : mCamType{camType}
    , mCpuClient{cpuClient}
    , mCameraControl{cameraControl}
    , mSysActor{sysActor}
    , mSysActorEnabled{false}
    , mSystemState{0}
{
}

void CameraSystemHandler::onPowerStateChanged(bool active) { setPowerOn(active); }

void CameraSystemHandler::setPowerOn(bool isPowerOn)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraSystemHandler_setPowerOn, static_cast<bool>(isPowerOn));
    std::lock_guard<std::mutex> lock{mMutex};
    if (mSystemState.test(PowerBit) != isPowerOn) {
        mSystemState.set(PowerBit, isPowerOn);
        if (mSystemState.test(PowerBit)) {
            mCpuClient.activate();
        }
        else {
            mCpuClient.deactivate();
        }
        MLOGI(LogFuncId::NRVC, LogId::CameraSystemHandler_setPowerOn_vcpu_state,
              static_cast<bool>(mSystemState.test(PowerBit)));
        updateSysActor();
    }
}

void CameraSystemHandler::onIgnStatusChanged(bool isIgnitionOn)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraSystemHandler_onIgnStatusChanged,
          static_cast<bool>(isIgnitionOn));

    std::lock_guard<std::mutex> lock{mMutex};
    if (mSystemState.test(IgnBit) != isIgnitionOn) {
        mSystemState.set(IgnBit, isIgnitionOn);
        if (mCamType == CamType::CT_DRVC && mSystemState.test(PowerBit) &&
            !mSystemState.test(SwrBit)) {
            if (isIgnitionOn) {
                mCameraControl.open();
            }
            else {
                mCameraControl.close();
            }
            MLOGI(LogFuncId::NRVC,
                  LogId::CameraSystemHandler_onIgnStatusChanged_camera_control_state,
                  static_cast<bool>(isIgnitionOn));
        }
        updateSysActor();
    }
}

void CameraSystemHandler::enableCameraRole()
{
    MLOGI(LogFuncId::NRVC, LogId::CameraSystemHandler_enableCameraRole);
    std::lock_guard<std::mutex> lock{mMutex};
    if (!mSystemState.test(SwrBit)) {
        mSystemState.set(SwrBit);
        updateSysActor();
    }
}

void CameraSystemHandler::updateSysActor()
{
    if (mSysActor) {
        if (mSystemState.all() != mSysActorEnabled) {
            if (mSystemState.all()) {
                mSysActor->enable();
            }
            else {
                mSysActor->disable();
            }
            mSysActorEnabled = mSystemState.all();
            MLOGI(LogFuncId::NRVC, LogId::CameraSystemHandler_updateSysActor,
                  static_cast<bool>(mSysActorEnabled));
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
