/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

CameraStatusSubscription::CameraStatusSubscription(std::shared_ptr<IDispatcher> dispatcher,
                                                   ICameraTypeProvider& cameraTypeProvider)
    : SubscriptionBase(dispatcher, "CameraStatusSubscription")
    , mCameraStatus(ICameraStatusListener::CAMERA_DEFAULT)
    , mCameraTypeProvider{cameraTypeProvider}
    , mIsRoleChanged{false}
{
}

void CameraStatusSubscription::sendCameraStatus(ECameraEvent event)
{
    notifySubscribers(getRegistrationWork(event));
}

SubscriptionBase<ICameraStatusListener>::NotificationWork
CameraStatusSubscription::getRegistrationWork(ECameraEvent event)
{
    SubscriptionBase<ICameraStatusListener>::NotificationWork notificator;

    if (mCameraTypeProvider.getCameraType() != CamType::CT_NOCAM) {
        notificator = [cameraStatus = convertCameraEventToCameraStatus(event)](
                          ::android::sp<ICameraStatusListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onCameraStatusSet(cameraStatus);
                MLOGD(LogFuncId::NRVC, LogId::CameraStatusSubscription_notificationWork, handle,
                      static_cast<int32_t>(cameraStatus));
            }
        };
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::CameraStatusSubscription_notificationWork_UnavailableCamera);
    }

    return notificator;
}

// Work on a new listener registration and camera status change is the same.
SubscriptionBase<ICameraStatusListener>::NotificationWork
CameraStatusSubscription::getRegistrationWork()
{
    SubscriptionBase<ICameraStatusListener>::NotificationWork notificator;

    if (mCameraTypeProvider.getCameraType() != CamType::CT_NOCAM) {
        notificator = [cameraStatus =
                           mCameraStatus.load()](::android::sp<ICameraStatusListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onCameraStatusSet(cameraStatus);
                MLOGD(LogFuncId::NRVC, LogId::CameraStatusSubscription_notificationWork, handle,
                      static_cast<int32_t>(cameraStatus));
            }
        };
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::CameraStatusSubscription_notificationWork_UnavailableCamera);
    }

    return notificator;
}

void CameraStatusSubscription::onCameraEvent(InternalCameraEvent event)
{
    if (event.isMainCamera()) {
        auto cameraEvent = event.getEvent();
        if (cameraEventToCameraStatus(cameraEvent) &&
            !(cameraEvent == ECameraEvent::ECameraStopChatteringActivated && !mIsRoleChanged)) {
            notifySubscribers(getRegistrationWork());
        }
    }
}

int32_t CameraStatusSubscription::convertCameraEventToCameraStatus(ECameraEvent inCameraEvent) const
{
    int32_t status = ICameraStatusListener::CAMERA_UNAVAILABLE;
    switch (inCameraEvent) {
    case ECameraEvent::ECameraBlocked:
        status = ICameraStatusListener::CAMERA_BLOCKED;
        break;
    case ECameraEvent::ECameraActivated:
        status = ICameraStatusListener::CAMERA_ACTIVATED;
        break;
    case ECameraEvent::ECameraActivatedManually:
        status = ICameraStatusListener::CAMERA_ACTIVATED_MANUALLY;
        break;
    case ECameraEvent::ECameraStarted:
        status = ICameraStatusListener::CAMERA_STARTED;
        break;
    case ECameraEvent::ECameraDeactivated:
        status = ICameraStatusListener::CAMERA_DEACTIVATED;
        break;
    case ECameraEvent::ECameraStopped:
        status = ICameraStatusListener::CAMERA_STOPPED;
        break;
    case ECameraEvent::ECameraUnavailable:
        status = ICameraStatusListener::CAMERA_UNAVAILABLE;
        break;
    case ECameraEvent::ECameraStopChatteringActivated:
        status = ICameraStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED;
        break;
    case ECameraEvent::ECameraBedExtenderAvailable:
        status = ICameraStatusListener::CAMERA_BEDEXTENDER;
        break;
    case ECameraEvent::ECameraFailed:
        status = ICameraStatusListener::CAMERA_FAILED;
        break;
    default:
        MLOGD(LogFuncId::NRVC,
              LogId::CameraStatusSubscription_cameraEventToCameraStatus_DidntConvert,
              static_cast<int>(inCameraEvent));
        break;
    }

    return status;
}

bool CameraStatusSubscription::cameraEventToCameraStatus(ECameraEvent inCameraEvent)
{
    bool converted = true;
    switch (inCameraEvent) {
    case ECameraEvent::ECameraActivated:
        mCameraStatus = ICameraStatusListener::CAMERA_ACTIVATED;
        break;
    case ECameraEvent::ECameraActivatedManually:
        mCameraStatus = ICameraStatusListener::CAMERA_ACTIVATED_MANUALLY;
        break;
    case ECameraEvent::ECameraStarted:
        mCameraStatus = ICameraStatusListener::CAMERA_STARTED;
        break;
    case ECameraEvent::ECameraDeactivated:
        mCameraStatus = ICameraStatusListener::CAMERA_DEACTIVATED;
        break;
    case ECameraEvent::ECameraStopped:
        mCameraStatus = ICameraStatusListener::CAMERA_STOPPED;
        break;
    case ECameraEvent::ECameraUnavailable:
        mCameraStatus = ICameraStatusListener::CAMERA_UNAVAILABLE;
        break;
    case ECameraEvent::ECameraStopChatteringActivated:
        mCameraStatus = ICameraStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED;
        break;
    case ECameraEvent::ECameraBedExtenderAvailable:
        mCameraStatus = ICameraStatusListener::CAMERA_BEDEXTENDER;
        break;
    case ECameraEvent::ECameraFailed:
        mCameraStatus = ICameraStatusListener::CAMERA_FAILED;
        break;
    default:
        converted = false;

        break;
    }

    if (converted) {
        MLOGD(LogFuncId::NRVC, LogId::CameraStatusSubscription_cameraEventToCameraStatus,
              static_cast<int>(inCameraEvent), static_cast<int32_t>(mCameraStatus));
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraStatusSubscription_cameraEventToCameraStatus_DidntConvert,
              static_cast<int>(inCameraEvent));
    }

    return converted;
}

void CameraStatusSubscription::onRoleChanged() { mIsRoleChanged = true; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
