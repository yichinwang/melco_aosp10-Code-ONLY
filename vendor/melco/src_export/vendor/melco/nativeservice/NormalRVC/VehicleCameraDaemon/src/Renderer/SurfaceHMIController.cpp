/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceHMIController.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SurfaceHMIController::SurfaceHMIController(std::weak_ptr<ISurfaceHolder> surfaceHolder_HMI,
                                           std::weak_ptr<ITargetCameraProvider> cameraTargetProvider)
    : mHMISurfaceHolder(surfaceHolder_HMI)
    , mCameraTargetProvider(cameraTargetProvider)
{
}

void SurfaceHMIController::onCameraActivated(bool isActivated)
{
    if (isActivated) {
        showHMISurface();
    }
    else {
        auto cameraTargetProvider = mCameraTargetProvider.lock();
        if (cameraTargetProvider) {
            if (cameraTargetProvider->isAllCamerasClosed()) {
                hideHMISurface();
            }
        }
    }
}

void SurfaceHMIController::showHMISurface()
{
    bool status = false;
    auto surfaceControl = mHMISurfaceHolder.lock();
    if (surfaceControl && !surfaceControl->isSurfaceVisible()) {
        status = surfaceControl->showSurface();
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHMIController_showHMISurface, status);
    }
}

void SurfaceHMIController::hideHMISurface()
{
    bool status = false;
    auto surfaceControl = mHMISurfaceHolder.lock();
    if (surfaceControl && surfaceControl->isSurfaceVisible()) {
        status = surfaceControl->hideSurface();
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHMIController_hideHMISurface, status);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
