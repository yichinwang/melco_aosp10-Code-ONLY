/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SettingSubscription.h"

#include "Base/SubscriptionBase.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

namespace {
LogId getLogId(ESettingType setting)
{
    LogId result;
    switch (setting) {
    case ESettingType::DELAY:
        result = SettingSubscription_notificationWork_delay;
        break;
    case ESettingType::DYNAMIC_GUIDELINE:
        result = SettingSubscription_notificationWork_guideline;
        break;
    case ESettingType::SVC_DELAY:
        result = SettingSubscription_notificationWork_SVC_Delay;
        break;
    case ESettingType::SVC_GUIDELINE:
        result = SettingSubscription_notificationWork_SVC_Guidelines;
        break;
    case ESettingType::FFC_GUIDELINE:
        result = SettingSubscription_notificationWork_Fwrd_Cam_Guidelines;
        break;
    case ESettingType::VIRTUAL_WALL:
        result = SettingSubscription_notificationWork_virtual_wall;
        break;
    case ESettingType::SWING_DOORS:
        result = SettingSubscription_notificationWork_swing_doors;
        break;
    case ESettingType::STATIC_GUIDELINE:
        result = SettingSubscription_notificationWork_static_guideline;
        break;
    case ESettingType::CHMSL_GUIDELINE:
        result = SettingSubscription_notificationWork_static_chmslguideline;
        break;
    case ESettingType::DYNAMIC_CHMSL_CENTERLINE:
        result = SettingSubscription_notificationWork_static_centerline;
        break;
    default:
        result = SettingSubscription_notificationWork_error_log;
        break;
    }

    return result;
}
}  // namespace

SettingSubscription::SettingSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "SettingSubscription")
{
}

SubscriptionBase<ISettingsListener>::NotificationWork SettingSubscription::getRegistrationWork()
{
    // Currently we do nothing when a new listener is added.
    return {};
}

void SettingSubscription::onSettingChanged(ESettingType setting, const SettingsVariant& value)
{
    MLOGD(LogFuncId::NRVC, LogId::SettingSubscription_onSettingChanged,
          static_cast<int32_t>(setting));
    auto changedValue = value.get<EVehicleSettingStatus>();
    if (changedValue) {
        MLOGD(LogFuncId::NRVC, LogId::SettingSubscription_onSettingChanged_new_value,
              static_cast<int32_t>(setting), static_cast<int32_t>(*changedValue));
        notifySubscribers([setting, changedValue](::android::sp<ISettingsListener>& listener) {
            int32_t handle = 0;

            bool onOffValue{*changedValue == EVehicleSettingStatus::ON};

            if (getSubscriberHandle(listener, handle)) {
                listener->onSettingSet(static_cast<int>(setting), onOffValue);
                MLOGD(LogFuncId::NRVC, getLogId(setting), handle, static_cast<int32_t>(setting),
                      onOffValue);
            }
        });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
