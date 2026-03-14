/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayViewSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
bool convertDisplayView(EDisplayView view, EDisplayView& outView)
{
    bool result{false};

    if (view >= EDisplayView::Sentinel) {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraDisplayViewSubscription_convertDisplayView_display_view_has_not_been_converted,
            static_cast<uint8_t>(view));
    }
    else {
        outView = view;
        result = true;
    }

    return result;
}
}  // namespace

CameraDisplayViewSubscription::CameraDisplayViewSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase{dispatcher, "DisplayViewSubscription"}
    , mDisplayView{EDisplayView::OFF}
{
}

void CameraDisplayViewSubscription::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mDisplayView != cameraDisplayData.CameraDisplayView) {
        if (convertDisplayView(cameraDisplayData.CameraDisplayView, mDisplayView)) {
            notifySubscribers(getRegistrationWork());
        }
    }
}

auto CameraDisplayViewSubscription::getRegistrationWork() -> NotificationWork
{
    auto displayView = static_cast<uint8_t>(mDisplayView);

    return [displayView](android::sp<IDisplayViewListener>& listener) {
        int32_t handle{};
        if (getSubscriberHandle(listener, handle)) {
            listener->onDisplayViewChanged(displayView);
            MLOGD(LogFuncId::NRVC, LogId::CameraDisplayViewSubscription_notificationWork,
                  static_cast<int32_t>(handle), static_cast<uint8_t>(displayView));
        }
    };
}
