/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualModeControllerSmart.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

ManualModeControllerSmart::ManualModeControllerSmart(std::weak_ptr<ICameraActor> manualControl,
                                                     std::weak_ptr<ICameraActor> shiftActor)
    : ManualModeController(manualControl, shiftActor)
{
}

void ManualModeControllerSmart::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    if (cameraDisplayData.CameraImageDefeatSts == EImageDefeat::PRESSED) {
        if (!disable()) {
            MLOGD(LogFuncId::NRVC,
                  LogId::ManualModeControllerSmart_onCameraDisplayNotification_CameraWasNotStopped);
        }
    }
}
