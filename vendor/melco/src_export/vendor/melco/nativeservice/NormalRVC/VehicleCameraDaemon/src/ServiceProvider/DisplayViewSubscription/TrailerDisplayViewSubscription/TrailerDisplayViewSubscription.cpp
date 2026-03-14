/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerDisplayViewSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

TrailerDisplayViewSubscription::TrailerDisplayViewSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase{dispatcher, "DisplayViewSubscription"}
    , mTrailerInfo{ETrailerInfo::NOT_PROGRAMMED}
    , mTrailerDisplayView{ETrailerDisplayView::OFF}
{
}

void TrailerDisplayViewSubscription::onTrailerDisplayNotification(
    const TrailerDisplayViewData& trailerDisplayData)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mTrailerInfo != trailerDisplayData.TrailerInfo ||
        mTrailerDisplayView != trailerDisplayData.TrailerDisplayView) {
        mTrailerInfo = trailerDisplayData.TrailerInfo;
        mTrailerDisplayView = trailerDisplayData.TrailerDisplayView;
        notifySubscribers(getRegistrationWork());
    }
}

void TrailerDisplayViewSubscription::onTrailerInfoNotification(ETrailerInfo trailerInfo)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mTrailerInfo != trailerInfo) {
        mTrailerInfo = trailerInfo;
        notifySubscribers(getRegistrationWork());
    }
}

auto TrailerDisplayViewSubscription::getRegistrationWork() -> NotificationWork
{
    auto trailerDisplayView = static_cast<uint8_t>(mTrailerDisplayView);
    auto trailerInfo = static_cast<uint8_t>(mTrailerInfo);

    return [trailerDisplayView, trailerInfo](android::sp<ITrailerViewListener>& listener) {
        int32_t handle{};
        if (getSubscriberHandle(listener, handle)) {
            listener->onTrailerViewChanged(trailerInfo, trailerDisplayView);
            MLOGD(LogFuncId::NRVC, LogId::TrailerViewSubscription_notificationWork,
                  static_cast<int32_t>(handle), static_cast<uint8_t>(trailerInfo),
                  static_cast<uint8_t>(trailerDisplayView));
        }
    };
}
