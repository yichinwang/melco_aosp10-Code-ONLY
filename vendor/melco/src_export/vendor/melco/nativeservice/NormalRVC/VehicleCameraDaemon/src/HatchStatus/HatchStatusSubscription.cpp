/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HatchStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

HatchStatusSubscription::HatchStatusSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "HatchStatusSubscription")
{
}

auto HatchStatusSubscription::getRegistrationWork() -> NotificationWork
{
    // Currently we do nothing when a new listener is added.
    return {};
}

void HatchStatusSubscription::onHatchStatusChanged(bool isHatchOpened)
{
    notifySubscribers([isHatchOpened](::android::sp<IHatchStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onHatchStatusChanged(isHatchOpened);
            MLOGD(LogFuncId::NRVC,
                  LogId::HatchStatusSubscription_onHatchStatusChanged_notificationWork, handle,
                  static_cast<int32_t>(isHatchOpened));
        }
    });
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
