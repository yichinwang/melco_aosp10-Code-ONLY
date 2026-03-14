/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OptionalCameraButtonPressSubscription.h"
#include "ConfigProvider/OptionCamTypeProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

OptionalCameraButtonPressSubscription::OptionalCameraButtonPressSubscription(
    std::shared_ptr<IDispatcher> dispatcher,
    IOptionCamTypeProvider& optionCamTypeProvider)
    : SubscriptionBase{dispatcher, "OptionalCameraButtonPressSubscription"}
    , mOptionCamTypeProvider{optionCamTypeProvider}
    , mIsOptionalCamButtonPressed{false}
    , mAuxCamSts{EAuxCamSts::NOT_PRESSED}
{
}

void OptionalCameraButtonPressSubscription::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    EAuxCamSts newAuxCamSts = cameraDisplayData.CameraAuxCamSts;

    if (newAuxCamSts != mAuxCamSts) {
        mAuxCamSts = newAuxCamSts;
        mIsOptionalCamButtonPressed = (mAuxCamSts == EAuxCamSts::PRESSED) ? true : false;
        notifySubscribers(getRegistrationWork());
    }
}

auto OptionalCameraButtonPressSubscription::getRegistrationWork() -> NotificationWork
{
    SubscriptionBase<IOptionalCameraButtonPressListener>::NotificationWork notificator;

    notificator = [isOptionalCamButtonPressed = mIsOptionalCamButtonPressed,
                   isTrailer = isTrailerSetUp()](
                      ::android::sp<IOptionalCameraButtonPressListener>& listener) {
        int32_t handle = 0;
        int cameraButtonPressStatus{IOptionalCameraButtonPressListener::CAMERA_BUTTON_NOT_PRESSED};

        if (isOptionalCamButtonPressed) {
            cameraButtonPressStatus = isTrailer
                                          ? IOptionalCameraButtonPressListener::CAMERA_BUTTON_AUX2
                                          : IOptionalCameraButtonPressListener::CAMERA_BUTTON_AUX1;
        }

        if (getSubscriberHandle(listener, handle)) {
            listener->onOptionalCameraButtonPressed(cameraButtonPressStatus);
            MLOGD(LogFuncId::NRVC, LogId::OptionalCameraButtonPressSubscription_notificationWork,
                  static_cast<int32_t>(cameraButtonPressStatus));
        }
    };

    return notificator;
}

bool OptionalCameraButtonPressSubscription::isTrailerSetUp()
{
    bool result{false};
    auto orderedCameras = mOptionCamTypeProvider.getOrderedOptionCameras();
    for (auto& optCamera : orderedCameras) {
        if (optCamera == EOptionCamType::OC_TRAILER) {
            result = true;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
