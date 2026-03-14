/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZoomManager.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::binder::Status;

// Messages to be used as part of exceptions for Java clients:
namespace err_msg {
const char* AIDL_RETURN_IS_NOT_INITIALIZED_ZOOM_MANAGER = "Returned value is not initialized";
}  // namespace err_msg

ZoomManager::ZoomManager(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "ZoomManager")
    , mZoomButtonStatus{GRAY_OUT_ZOOM_BUTTON}
{
}

SubscriptionBase<IZoomButtonStatusListener>::NotificationWork ZoomManager::getRegistrationWork()
{
    int32_t state = mZoomButtonStatus;

    return [state](android::sp<IZoomButtonStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onZoomButtonStatusUpdate(state);

            MLOGD(LogFuncId::NRVC, LogId::ZoomManager_getRegistrationWork_call, handle, state);
        }
    };
}

void ZoomManager::onZoomButtonStatusUpdate(int32_t state)
{
    mZoomButtonStatus = state;

    SubscriptionBase::notifySubscribers([state](android::sp<IZoomButtonStatusListener>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onZoomButtonStatusUpdate(state);

            MLOGD(LogFuncId::NRVC, LogId::ZoomManager_onZoomButtonStatusUpdate_notifySubscribers,
                  handle, state);
        }
    });
}

Status ZoomManager::setZoomButtonPressState(bool isButtonPress)
{
    MLOGD(LogFuncId::NRVC, LogId::ZoomManager_setButtonPressState_readValue, isButtonPress);
    if (!isButtonPress) {
        notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::NotPressed);
        onZoomButtonStatusUpdate(mZoomButtonStatus);
    }
    else {
        notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::Pressed);
    }
    return Status::ok();
}

Status ZoomManager::getZoomButtonStatus(int32_t* _aidl_return)
{
    Status ret = Status::ok();
    if (_aidl_return != nullptr) {
        MLOGD(LogFuncId::NRVC, LogId::ZoomManager_getZoomManagerState_sendValue,
              static_cast<int32_t>(mZoomButtonStatus));
        *_aidl_return = mZoomButtonStatus;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ZoomManager_getZoomManagerState_nullPtr);
        ret = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC, err_msg::AIDL_RETURN_IS_NOT_INITIALIZED_ZOOM_MANAGER);
    }
    return ret;
}

Status ZoomManager::addZoomButtonStatusListener(
    const android::sp<IZoomButtonStatusListener>& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::ZoomManager_addZoomButtonStatusListener);
    SubscriptionBase::addSubscriber(listener);
    return Status::ok();
}

Status ZoomManager::removeZoomButtonStatusListener(
    const android::sp<IZoomButtonStatusListener>& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::ZoomManager_removeZoomButtonStatusListener);
    SubscriptionBase::removeSubscriber(listener);
    return Status::ok();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
