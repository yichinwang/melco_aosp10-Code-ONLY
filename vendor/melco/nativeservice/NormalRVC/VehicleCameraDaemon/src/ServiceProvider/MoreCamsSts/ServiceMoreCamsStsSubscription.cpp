/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceMoreCamsStsSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ServiceMoreCamsStsSubscription::ServiceMoreCamsStsSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase{dispatcher, "MoreCamsStsSubscription"}
{
}

void ServiceMoreCamsStsSubscription::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    std::lock_guard<std::mutex> lock(mMutex);

    mIsPressed = static_cast<int32_t>(cameraDisplayData.CameraImageMoreCamsSts);
    notifySubscribers(getRegistrationWork());
}

void ServiceMoreCamsStsSubscription::onTrailerDisplayNotification(
    const TrailerDisplayViewData& trailerDisplayData)
{
    std::lock_guard<std::mutex> lock(mMutex);

    mIsPressed = static_cast<int32_t>(trailerDisplayData.TrailerImageMoreCamsSts);
    notifySubscribers(getRegistrationWork());
}

void ServiceMoreCamsStsSubscription::onCameraImageShown(ECameraTarget camera)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mCamera = camera;
}

auto ServiceMoreCamsStsSubscription::getRegistrationWork() -> NotificationWork
{
    SubscriptionBase<IServiceMoreCamsStsListener>::NotificationWork notificator;

    notificator = [status = mIsPressed,
                   camera = mCamera](::android::sp<IServiceMoreCamsStsListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            if (isValidCameraValue(camera)) {
                listener->onMoreCamsStsChanged(status, static_cast<int32_t>(camera));
                MLOGD(LogFuncId::NRVC, LogId::ServiceMoreCamsStsSubscription_notificationWork,
                      static_cast<int32_t>(handle), static_cast<int32_t>(status),
                      static_cast<int32_t>(camera));
            }
        }
    };

    return notificator;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
