/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AuxButtonSubscription.h"

#include <utils/String16.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

AuxButtonSubscription::AuxButtonSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "AuxSettingSubscription")
{
}

SubscriptionBase<IAuxButtonNameListener>::NotificationWork
AuxButtonSubscription::getRegistrationWork()
{
    return {};
}

void AuxButtonSubscription::onSettingChanged(ESettingType setting, const SettingsVariant& value)
{
    auto changedValue = value.get<std::string>();
    if (changedValue) {
        notifySubscribers([setting, changedValue](::android::sp<IAuxButtonNameListener>& listener) {
            int32_t handle = 0;

            if (getSubscriberHandle(listener, handle)) {
                listener->onAuxButtonValueUpdate(static_cast<int>(setting),
                                                 ::android::String16((*changedValue).c_str()));
            }
        });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
