/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DynamicGridStatusSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DynamicGridStatusSubscription::DynamicGridStatusSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "DynamicGridStatusSubscription")
{
}

SubscriptionBase<IDynamicGridStatusListener>::NotificationWork
DynamicGridStatusSubscription::getRegistrationWork()
{
    return [dynamicGridSts = mDynamicGridSts](::android::sp<IDynamicGridStatusListener>& listener) {
        int32_t handle = 0;

        if (getSubscriberHandle(listener, handle)) {
            listener->onDynamicGridStatusUpdate(static_cast<bool>(dynamicGridSts));
            MLOGD(LogFuncId::NRVC, LogId::DynamicGridStatusSubscription_notificationWork,
                  static_cast<uint8_t>(dynamicGridSts));
        }
    };
}

void DynamicGridStatusSubscription::onDynamicGridSts(EDynamicGridSts dynamicSts)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mDynamicGridSts != dynamicSts) {
        mDynamicGridSts = dynamicSts;
        notifySubscribers(getRegistrationWork());
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
