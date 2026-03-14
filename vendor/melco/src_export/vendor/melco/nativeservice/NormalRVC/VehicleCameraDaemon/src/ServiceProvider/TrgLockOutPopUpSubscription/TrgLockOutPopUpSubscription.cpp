/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "src/ServiceProvider/TrgLockOutPopUpSubscription/TrgLockOutPopUpSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const int TRG_MAX_SPEED{130};
}

TrgLockOutPopUpSubscription::TrgLockOutPopUpSubscription(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "TrgLockOutPopUpSubscription")
{
}

void TrgLockOutPopUpSubscription::checkTrgPopUpLockOutChanged()
{
    bool showTrgPopUpLockOut = (mIsSpeedGreater && mIsView && mIsTgwStatusSVC);

    if (mShowTrgPopUpLockOut != showTrgPopUpLockOut) {
        mShowTrgPopUpLockOut = showTrgPopUpLockOut;
        MLOGI(LogFuncId::NRVC,
              LogId::TrgLockOutPopUpSubscription_checkTrgPopUpLockOutChanged_showTrg_changed,
              static_cast<bool>(mShowTrgPopUpLockOut));
        notifySubscribers(getRegistrationWork());
    }
}

void TrgLockOutPopUpSubscription::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    bool isView = (cameraDisplayData.CameraDisplayView == EDisplayView::VIEW_7);

    std::lock_guard<std::mutex> lock(mMutex);

    if (cameraDisplayData.CameraImageMoreCamsSts != EImageMoreCamsSts::NOT_PRESSED) {
        mIsMoreCamsButtonPressed = true;
        mIsTgwStatusSVC = false;
    }

    if (isView != mIsView) {
        MLOGI(LogFuncId::NRVC,
              LogId::TrgLockOutPopUpSubscription_onCameraDispalyNotification_view_changed,
              static_cast<uint8_t>(cameraDisplayData.CameraDisplayView));
        mIsView = isView;

        checkTrgPopUpLockOutChanged();
    }
}

void TrgLockOutPopUpSubscription::onSpeed(SpeedData speedData)
{
    uint16_t speed = speedData.vehicleSpeed;

    bool isSpeedGreater = (speed >= TRG_MAX_SPEED);
    std::lock_guard<std::mutex> lock(mMutex);
    if (mIsSpeedGreater != isSpeedGreater) {
        MLOGI(LogFuncId::NRVC, LogId::TrgLockOutPopUpSubscription_onSpeed_isSpeedGreater_changed,
              static_cast<bool>(isSpeedGreater));
        mIsSpeedGreater = isSpeedGreater;

        checkTrgPopUpLockOutChanged();
    }
}

void TrgLockOutPopUpSubscription::onTgwCameraDispStatChange()
{
    if (mIsMoreCamsButtonPressed) {
        std::lock_guard<std::mutex> lock(mMutex);

        mIsTgwStatusSVC = true;
        MLOGI(LogFuncId::NRVC,
              LogId::TrgLockOutPopUpSubscription_onTgwCameraDispStatChange_isTgwStatusSVC_changed,
              static_cast<bool>(mIsTgwStatusSVC));

        mIsMoreCamsButtonPressed = false;

        checkTrgPopUpLockOutChanged();
    }
}

SubscriptionBase<ITrgLockOutPopUpListener>::NotificationWork
TrgLockOutPopUpSubscription::getRegistrationWork()
{
    return [status = mShowTrgPopUpLockOut](android::sp<ITrgLockOutPopUpListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onTrgLockOutPopUpStatusChange(status);
        }
    };
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com