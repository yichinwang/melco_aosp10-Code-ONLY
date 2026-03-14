/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "THAStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

THAStatusSubscription::THAStatusSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "THAStatusSubscription")
    , mTHAStatus{ITHAStatusListenerExt::SNA}
{
}

SubscriptionBase<ITHAStatusListenerExt>::NotificationWork
THAStatusSubscription::getRegistrationWork()
{
    int thaStatus = mTHAStatus;
    MLOGI(LogFuncId::NRVC, LogId::THAStatusSubscription_getRegistrationWork, thaStatus);
    return [thaStatus](::android::sp<ITHAStatusListenerExt>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onTHAStatusChanged(thaStatus);
            MLOGD(LogFuncId::NRVC, LogId::THAStatusSubscription_onTHAStatusChanged_notificationWork,
                  handle, static_cast<int32_t>(thaStatus));
        }
    };
}

void THAStatusSubscription::onStatusChanged(ETHAStatus thaStatus)
{
    bool processed{true};
    int status{};

    switch (thaStatus) {
    case ETHAStatus::INITIAL:
        status = ITHAStatusListenerExt::INITIAL;
        break;
    case ETHAStatus::IDLE:
        status = ITHAStatusListenerExt::IDLE;
        break;
    case ETHAStatus::ENABLED:
        status = ITHAStatusListenerExt::ENABLED;
        break;
    case ETHAStatus::ENGAGED:
        status = ITHAStatusListenerExt::ENGAGED;
        break;
    case ETHAStatus::COMPLETE:
        status = ITHAStatusListenerExt::COMPLETE;
        break;
    case ETHAStatus::FAULTED:
        status = ITHAStatusListenerExt::FAULTED;
        break;
    case ETHAStatus::SNA:
        status = ITHAStatusListenerExt::SNA;
        break;
    default:
        processed = false;
        break;
    }

    if (processed) {
        mTHAStatus = status;
        notifySubscribers([status](::android::sp<ITHAStatusListenerExt>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onTHAStatusChanged(status);
                MLOGD(LogFuncId::NRVC,
                      LogId::THAStatusSubscription_onTHAStatusChanged_notificationWork, handle,
                      static_cast<int32_t>(status));
            }
        });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
