/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraRoleSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com::mitsubishielectric::ahu::normalrvc {

CameraRoleSubscription::CameraRoleSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "CameraRoleSubscription")
    , mCameraRoleChanged(false)
{
}

auto CameraRoleSubscription::getRegistrationWork() -> NotificationWork
{
    NotificationWork notificator;
    if (mCameraRoleChanged) {
        notificator = [](::android::sp<ICameraRoleStatusListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onCameraRoleChanged();
                MLOGD(LogFuncId::NRVC, LogId::CameraRoleSubscription_notificationWork, handle);
            }
        };
    }
    return notificator;
}

void CameraRoleSubscription::onCameraRoleChanged()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraRoleSubscription_onRoleChanged);
    mCameraRoleChanged = true;
    notifySubscribers(getRegistrationWork());
}

bool CameraRoleSubscription::isCameraRoleChanged() const { return mCameraRoleChanged; }

}  // namespace com::mitsubishielectric::ahu::normalrvc
