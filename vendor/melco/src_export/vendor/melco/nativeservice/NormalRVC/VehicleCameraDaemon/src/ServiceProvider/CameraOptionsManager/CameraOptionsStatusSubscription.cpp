/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraOptionsStatusSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::lock_guard;
using std::mutex;

CameraOptionsStatusSubscription::CameraOptionsStatusSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "CameraOptionsStatusSubscription")
    , mStatus{static_cast<int32_t>(ICameraOptionsStatusListener::CAMERA_DEFAULT)}
    , mCamera{ECameraTarget::MainCam}
{
}

void CameraOptionsStatusSubscription::onCameraEvent(InternalCameraEvent event)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mCamera = event.getCamera();
    if (isValidSubCameraValue(mCamera)) {
        if (cameraEventToCameraStatus(event.getEvent())) {
            notifySubscribers(getRegistrationWork());
        }
    }
}

void CameraOptionsStatusSubscription::sendCameraOptionsStatus(ECameraTarget camera,
                                                              ECameraEvent event)
{
    if (isValidSubCameraValue(camera)) {
        notifySubscribers(getRegistrationWork(camera, event));
    }
}

SubscriptionBase<ICameraOptionsStatusListener>::NotificationWork
CameraOptionsStatusSubscription::getRegistrationWork(ECameraTarget cameraTarget, ECameraEvent event)
{
    SubscriptionBase<ICameraOptionsStatusListener>::NotificationWork notificator;

    notificator = [status = convertCameraEventToCameraStatus(event),
                   camera = cameraTarget](::android::sp<ICameraOptionsStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onCameraStatusSet(static_cast<int32_t>(status), static_cast<int32_t>(camera));

            MLOGD(LogFuncId::NRVC, LogId::CameraOptionsStatusSubscription_notificationWork, handle,
                  static_cast<int32_t>(status), static_cast<int32_t>(camera));
        }
    };

    return notificator;
}

SubscriptionBase<ICameraOptionsStatusListener>::NotificationWork
CameraOptionsStatusSubscription::getRegistrationWork()
{
    SubscriptionBase<ICameraOptionsStatusListener>::NotificationWork notificator;

    notificator = [status = mStatus,
                   camera = mCamera](::android::sp<ICameraOptionsStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onCameraStatusSet(static_cast<int32_t>(status), static_cast<int32_t>(camera));

            MLOGD(LogFuncId::NRVC, LogId::CameraOptionsStatusSubscription_notificationWork, handle,
                  static_cast<int32_t>(status), static_cast<int32_t>(camera));
        }
    };

    return notificator;
}

int32_t CameraOptionsStatusSubscription::convertCameraEventToCameraStatus(
    ECameraEvent inCameraEvent) const
{
    int32_t status = ICameraOptionsStatusListener::CAMERA_UNAVAILABLE;
    switch (inCameraEvent) {
    case ECameraEvent::ECameraBlocked:
        status = ICameraOptionsStatusListener::CAMERA_BLOCKED;
        break;
    case ECameraEvent::ECameraActivated:
        status = ICameraOptionsStatusListener::CAMERA_ACTIVATED;
        break;
    case ECameraEvent::ECameraActivatedManually:
        status = ICameraOptionsStatusListener::CAMERA_ACTIVATED_MANUALLY;
        break;
    case ECameraEvent::ECameraStarted:
        status = ICameraOptionsStatusListener::CAMERA_STARTED;
        break;
    case ECameraEvent::ECameraDeactivated:
        status = ICameraOptionsStatusListener::CAMERA_DEACTIVATED;
        break;
    case ECameraEvent::ECameraStopped:
        status = ICameraOptionsStatusListener::CAMERA_STOPPED;
        break;
    case ECameraEvent::ECameraUnavailable:
        status = ICameraOptionsStatusListener::CAMERA_UNAVAILABLE;
        break;
    case ECameraEvent::ECameraStopChatteringActivated:
        status = ICameraOptionsStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED;
        break;
    case ECameraEvent::ECameraBedExtenderAvailable:
        status = ICameraOptionsStatusListener::CAMERA_BEDEXTENDER;
        break;
    default:
        break;
    }
    return status;
}

bool CameraOptionsStatusSubscription::cameraEventToCameraStatus(ECameraEvent inCameraEvent)
{
    bool converted = true;

    switch (inCameraEvent) {
    case ECameraEvent::ECameraActivated:
        mStatus = ICameraOptionsStatusListener::CAMERA_ACTIVATED;
        break;
    case ECameraEvent::ECameraActivatedManually:
        mStatus = ICameraOptionsStatusListener::CAMERA_ACTIVATED_MANUALLY;
        break;
    case ECameraEvent::ECameraStarted:
        mStatus = ICameraOptionsStatusListener::CAMERA_STARTED;
        break;
    case ECameraEvent::ECameraDeactivated:
        mStatus = ICameraOptionsStatusListener::CAMERA_DEACTIVATED;
        break;
    case ECameraEvent::ECameraStopped:
        mStatus = ICameraOptionsStatusListener::CAMERA_STOPPED;
        break;
    case ECameraEvent::ECameraUnavailable:
        mStatus = ICameraOptionsStatusListener::CAMERA_UNAVAILABLE;
        break;
    case ECameraEvent::ECameraStopChatteringActivated:
        mStatus = ICameraOptionsStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED;
        break;
    case ECameraEvent::ECameraBedExtenderAvailable:
        mStatus = ICameraOptionsStatusListener::CAMERA_BEDEXTENDER;
        break;
    default:
        converted = false;
        break;
    }

    if (converted) {
        MLOGD(LogFuncId::NRVC, LogId::CameraOptionsStatusSubscription_cameraEventToCameraStatus,
              static_cast<int32_t>(inCameraEvent), static_cast<int32_t>(mStatus));
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraOptionsStatusSubscription_cameraEventToCameraStatus_DidntConvert,
              static_cast<int32_t>(inCameraEvent));
    }

    return converted;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
