/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StaticGridStatusSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

StaticGridStatusSubscription::StaticGridStatusSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "StaticGridStatusSubscription")
{
}

SubscriptionBase<IStaticGridStatusListener>::NotificationWork
StaticGridStatusSubscription::getRegistrationWork()
{
    return [staticGridSts = mStaticGridSts](::android::sp<IStaticGridStatusListener>& listener) {
        int32_t handle = 0;

        if (getSubscriberHandle(listener, handle)) {
            listener->onStaticGridStatusUpdate(static_cast<bool>(staticGridSts));
            MLOGD(LogFuncId::NRVC, LogId::StaticGridStatusSubscription_notificationWork,
                  static_cast<uint8_t>(staticGridSts));
        }
    };
}

void StaticGridStatusSubscription::onStaticGridSts(EStaticGridSts staticSts)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mStaticGridSts != staticSts) {
        mStaticGridSts = staticSts;
        notifySubscribers(getRegistrationWork());
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
