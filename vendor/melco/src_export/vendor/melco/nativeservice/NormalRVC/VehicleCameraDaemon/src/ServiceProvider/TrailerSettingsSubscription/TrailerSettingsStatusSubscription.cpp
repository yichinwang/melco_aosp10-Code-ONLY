/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettingsStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TrailerSettingsStatusSubscription::TrailerSettingsStatusSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase{dispatcher, "TrailerSettingsStatusSubscription"}
    , mStatus{ETrailerConnectedStatus::NOT_CONNECTED}
{
}

void TrailerSettingsStatusSubscription::onTrailerConnectedStatus(ETrailerConnectedStatus status)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mStatus != status) {
        mStatus = status;
        notifySubscribers(getRegistrationWork());
    }
}

auto TrailerSettingsStatusSubscription::getRegistrationWork() -> NotificationWork
{
    auto status = static_cast<uint8_t>(mStatus);

    return [status](android::sp<ITrailerSettingsStatusListener>& listener) {
        int32_t handle{};
        if (getSubscriberHandle(listener, handle)) {
            listener->onTrailerSettingsStatusChanged(status);
            MLOGD(LogFuncId::NRVC, LogId::TrailerSettingsStatusSubscription_notificationWork,
                  static_cast<int32_t>(handle), static_cast<uint8_t>(status));
        }
    };
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
