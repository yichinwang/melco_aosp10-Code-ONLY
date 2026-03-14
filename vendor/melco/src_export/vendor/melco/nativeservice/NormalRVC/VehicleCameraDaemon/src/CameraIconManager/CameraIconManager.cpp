/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraIconManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

// Messages to be used as part of exceptions for Java clients:
namespace {
const char* INPUT_PARAMETER_IS_NULL = "Input parameter is null";
}  // namespace

using android::binder::Status;

CameraIconManager::CameraIconManager(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "CameraIconManager")
    , mCameraIconStatus{DISABLE_CAMERA_ICON}
{
}

SubscriptionBase<ICameraIconStatusListener>::NotificationWork
CameraIconManager::getRegistrationWork()
{
    int32_t cameraIconStatus = mCameraIconStatus;
    MLOGI(LogFuncId::NRVC, LogId::CameraIconManager_getRegistrationWork, cameraIconStatus);
    return {[cameraIconStatus](::android::sp<ICameraIconStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onCameraIconStatusChange(cameraIconStatus);
            MLOGD(LogFuncId::NRVC, LogId::CameraIconManager_notificationWork, handle,
                  static_cast<int32_t>(cameraIconStatus));
        }
    }};
}

Status CameraIconManager::getCameraIconStatus(int32_t* _aidl_return)
{
    Status status =
        Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC, INPUT_PARAMETER_IS_NULL);
    if (nullptr != _aidl_return) {
        *_aidl_return = mCameraIconStatus;
        status = Status::ok();
    }
    return status;
}

void CameraIconManager::onCameraIconStatusChange(int32_t cameraIconStatus)
{
    mCameraIconStatus = cameraIconStatus;
    MLOGI(LogFuncId::NRVC, LogId::CameraIconManager_onCameraIconStatusChange, cameraIconStatus);
    notifySubscribers([cameraIconStatus](::android::sp<ICameraIconStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onCameraIconStatusChange(cameraIconStatus);
            MLOGD(LogFuncId::NRVC, LogId::CameraIconManager_notificationWork, handle,
                  static_cast<int32_t>(cameraIconStatus));
        }
    });
}

Status CameraIconManager::addCameraIconStatusListener(
    const android::sp<ICameraIconStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraIconManager_addCameraIconStatusListener);
    addSubscriber(listener);
    return Status::ok();
}

Status CameraIconManager::removeCameraIconStatusListener(
    const android::sp<ICameraIconStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraIconManager_removeCameraIconStatusListener);
    removeSubscriber(listener);
    return Status::ok();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
