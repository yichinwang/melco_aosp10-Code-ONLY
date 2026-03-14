/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettingsSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "TrailerSettings/TrailerSettings.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TrailerSettingsSubscription::TrailerSettingsSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase{dispatcher, "TrailerSettingsSubscription"}
    , mSettingsData{}
{
}

void TrailerSettingsSubscription::onTrailerSettingsData(const TrailerSettingsData& settingsData)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mSettingsData != settingsData) {
        mSettingsData = settingsData;
        notifySubscribers(getRegistrationWork());
    }
}

auto TrailerSettingsSubscription::getRegistrationWork() -> NotificationWork
{
    return [settingsData = mSettingsData](android::sp<ITrailerSettingsListener>& listener) {
        int32_t handle{};
        TrailerSettings trailerSettings(
            static_cast<uint16_t>(settingsData.height), static_cast<uint16_t>(settingsData.length),
            static_cast<uint8_t>(settingsData.type), static_cast<uint16_t>(settingsData.width));

        if (getSubscriberHandle(listener, handle)) {
            listener->onTrailerSettingsChanged(trailerSettings);
            MLOGD(LogFuncId::NRVC, LogId::TrailerSettingsSubscription_notificationWork,
                  static_cast<int32_t>(handle), static_cast<uint16_t>(settingsData.height),
                  static_cast<uint16_t>(settingsData.width),
                  static_cast<uint16_t>(settingsData.length),
                  static_cast<uint8_t>(settingsData.type));
        }
    };
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
