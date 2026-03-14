/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchControlSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TouchControlSubscription::TouchControlSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "TouchControlSubscription")
    , mRoleChanged(false)
{
}

auto TouchControlSubscription::getRegistrationWork() -> NotificationWork
{
    NotificationWork notificator;
    if (mRoleChanged) {
        notificator = [](::android::sp<ITouchControlListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onRoleChanged();
                MLOGD(LogFuncId::NRVC, LogId::TouchControlSubscription_notificationWork, handle);
            }
        };
    }
    return notificator;
}

void TouchControlSubscription::onRoleChanged()
{
    MLOGD(LogFuncId::NRVC, LogId::TouchControlSubscription_onRoleChanged);
    mRoleChanged = true;
    notifySubscribers(getRegistrationWork());
}

bool TouchControlSubscription::isRoleChanged() const { return mRoleChanged; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
