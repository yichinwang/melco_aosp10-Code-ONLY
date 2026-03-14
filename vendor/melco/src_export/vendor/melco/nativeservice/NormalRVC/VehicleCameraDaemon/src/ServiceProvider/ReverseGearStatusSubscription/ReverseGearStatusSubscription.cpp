/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReverseGearStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

ReverseGearStatusSubscription::ReverseGearStatusSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "ReverseGearStatusSubscription")
    , mIReverseGearStatus{IReverseGearStatusListenerExt::SNA}
{
}

SubscriptionBase<IReverseGearStatusListenerExt>::NotificationWork
ReverseGearStatusSubscription::getRegistrationWork()
{
    int iRevGear = mIReverseGearStatus;
    MLOGI(LogFuncId::NRVC, LogId::ReverseGearStatusSubscription_getRegistrationWork, iRevGear);
    return [iRevGear](::android::sp<IReverseGearStatusListenerExt>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onReverseGearStatusChanged(iRevGear);
            MLOGD(LogFuncId::NRVC,
                  LogId::ReverseGearStatusSubscription_onReverseGearStatusChanged_notificationWork,
                  handle, static_cast<int32_t>(iRevGear));
        }
    };
}

void ReverseGearStatusSubscription::onReverseGearStatusNotified(
    EReverseGearStatus reverseGearStatus)
{
    bool processed{true};
    int status{};
    switch (reverseGearStatus) {
    case EReverseGearStatus::NOT_INSERTED:
        status = IReverseGearStatusListenerExt::NOT_INSERTED;
        break;
    case EReverseGearStatus::INSERTED:
        status = IReverseGearStatusListenerExt::INSERTED;
        break;
    case EReverseGearStatus::NOT_USED:
        status = IReverseGearStatusListenerExt::NOT_USED;
        break;
    case EReverseGearStatus::SNA:
        status = IReverseGearStatusListenerExt::SNA;
        break;
    default:
        processed = false;
        break;
    }
    if (processed) {
        mIReverseGearStatus = status;
        notifySubscribers([status](::android::sp<IReverseGearStatusListenerExt>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onReverseGearStatusChanged(status);
                MLOGD(LogFuncId::NRVC,
                      LogId::
                          ReverseGearStatusSubscription_onReverseGearStatusChanged_notificationWork,
                      handle, static_cast<int32_t>(status));
            }
        });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
