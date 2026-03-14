/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceHMICameraEventAdapter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SurfaceHMICameraEventAdapter::SurfaceHMICameraEventAdapter()
    : mIsAnyCameraActivated{false}

{
}

void SurfaceHMICameraEventAdapter::onCameraEvent(InternalCameraEvent event)
{
    if (updateCamera(event)) {
        notifyListeners<&ISurfaceHMICameraEventListener::onCameraActivated>(mIsAnyCameraActivated);
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHMICameraEventAdapter_onCameraEvent_put_event,
              static_cast<int32_t>(event.getEvent()), static_cast<int8_t>(event.getCamera()));
    }
}

bool SurfaceHMICameraEventAdapter::updateCamera(InternalCameraEvent event)
{
    bool result{false};
    auto cameraEvent = event.getEvent();
    auto targetCamera = event.getCamera();
    if (cameraEvent == ECameraEvent::ECameraStarted ||
        cameraEvent == ECameraEvent::ECameraUnavailable) {
        if (!mActivatedCameras.count(targetCamera)) {
            mActivatedCameras.insert(targetCamera);
            result = true;
        }
    }
    else if (cameraEvent == ECameraEvent::ECameraDeactivated) {
        auto toErase = mActivatedCameras.find(targetCamera);
        if (toErase != mActivatedCameras.end()) {
            mActivatedCameras.erase(toErase);
            result = true;
        }
    }

    mIsAnyCameraActivated = !mActivatedCameras.empty();

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
