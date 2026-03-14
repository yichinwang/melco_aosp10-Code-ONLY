/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraConfiguration.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraConfiguration::CameraConfiguration(IEMFacade& EMFacade,
                                         IInternalCameraEventListener& cameraEventChangedListener)
    : mEMFacade{EMFacade}
    , mCameraEventChangedListener{cameraEventChangedListener}
{
}

void CameraConfiguration::onCameraEvent(InternalCameraEvent status)
{
    if (status.getEvent() == ECameraEvent::ECameraStarted) {
        if (!mEMFacade.collectSettings()) {
            MLOGW(LogFuncId::NRVC, LogId::CameraConfiguration_onCameraEvent_collectSettingsIsFalse);
        }
        mEMFacade.applyNormalModeSettings();
    }
    else if (status.getEvent() == ECameraEvent::ECameraStopped) {
        if (!mEMFacade.restoreSettings()) {
            MLOGW(LogFuncId::NRVC, LogId::CameraConfiguration_onCameraEvent_restoreSettingsIsFalse);
        }
    }

    mCameraEventChangedListener.onCameraEvent(status);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
