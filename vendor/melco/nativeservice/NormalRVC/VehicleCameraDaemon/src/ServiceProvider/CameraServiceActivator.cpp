/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraServiceActivator.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraServiceActivator::CameraServiceActivator(IActivationHolder& activationHolder,
                                               ICameraSystemHandler& cameraSystemHandler,
                                               ISurfaceManager& surfaceManager)
    : mActivationHolder(activationHolder)
    , mCameraSystemHandler{cameraSystemHandler}
    , mSurfaceManager{surfaceManager}
    , mActive{false}
{
}

void CameraServiceActivator::activate()
{
    MLOGI(LogFuncId::NRVC, LogId::CameraServiceActivator_activate_tryToActivate);

    {
        std::lock_guard<std::mutex> lock(mActivationMutex);
        if (mActive) {
            MLOGI(LogFuncId::NRVC, LogId::CameraServiceActivator_activate_alreadyActivated);

            return;
        }
        else {
            mActive = true;
        }
    }

    if (!mSurfaceManager.init()) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraServiceActivator_activate_failed_to_init_surface_manager);
    }

    mActivationHolder.setActivate();
    mCameraSystemHandler.enableCameraRole();
    MLOGI(LogFuncId::NRVC, LogId::CameraServiceActivator_activate_activationCompleted);
}

bool CameraServiceActivator::isActivated() const
{
    std::lock_guard<std::mutex> lock(mActivationMutex);
    return mActive;
}

void CameraServiceActivator::deactivate()
{
    {
        std::lock_guard<std::mutex> lock(mActivationMutex);
        if (mActive) {
            mActive = false;
            MLOGI(LogFuncId::NRVC, LogId::CameraServiceActivator_deactivate_deactivationCompleted);
        }
        else {
            MLOGI(LogFuncId::NRVC, LogId::CameraServiceActivator_deactivate_notActivated);
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
