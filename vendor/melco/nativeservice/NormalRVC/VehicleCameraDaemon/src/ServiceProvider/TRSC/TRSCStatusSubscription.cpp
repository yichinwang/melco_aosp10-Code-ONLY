/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TRSCStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

TRSCStatusSubscription::TRSCStatusSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "TRSCStatusSubscription")
    , mITRSCStatus{ITRSCStatusListenerExt::NOT_RECEIVED}
{
}

SubscriptionBase<ITRSCStatusListenerExt>::NotificationWork
TRSCStatusSubscription::getRegistrationWork()
{
    int iTrscStats = mITRSCStatus;
    MLOGI(LogFuncId::NRVC, LogId::TRSCStatusSubscription_getRegistrationWork, iTrscStats);
    return [iTrscStats](::android::sp<ITRSCStatusListenerExt>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onTRSCStatusChanged(iTrscStats);
            MLOGD(LogFuncId::NRVC,
                  LogId::TRSCStatusSubscription_onTrscStatusChanged_notificationWork, handle,
                  static_cast<int32_t>(iTrscStats));
        }
    };
}

void TRSCStatusSubscription::onStatusChanged(ETRSCStatus trscStatus)
{
    bool processed{true};
    int status{};
    switch (trscStatus) {
    case ETRSCStatus::STANDBY:
        status = ITRSCStatusListenerExt::STANDBY;
        break;
    case ETRSCStatus::CALIBRATING:
        status = ITRSCStatusListenerExt::CALIBRATING;
        break;
    case ETRSCStatus::PREACTIVE:
        status = ITRSCStatusListenerExt::PREACTIVE;
        break;
    case ETRSCStatus::ACTIVE:
        status = ITRSCStatusListenerExt::ACTIVE;
        break;
    case ETRSCStatus::SNA:
        status = ITRSCStatusListenerExt::SNA;
        break;
    case ETRSCStatus::NOT_RECEIVED:
        status = ITRSCStatusListenerExt::NOT_RECEIVED;
        break;
    default:
        processed = false;
        break;
    }
    if (processed) {
        mITRSCStatus = status;
        notifySubscribers([status](::android::sp<ITRSCStatusListenerExt>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onTRSCStatusChanged(status);
                MLOGD(LogFuncId::NRVC,
                      LogId::TRSCStatusSubscription_onTrscStatusChanged_notificationWork, handle,
                      static_cast<int32_t>(status));
            }
        });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
