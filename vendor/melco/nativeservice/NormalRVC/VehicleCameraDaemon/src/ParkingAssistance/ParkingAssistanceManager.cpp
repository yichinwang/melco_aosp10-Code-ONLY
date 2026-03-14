/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ParkingAssistanceManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ParkingAssistanceManager::ParkingAssistanceManager(std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "ParkingAssistanceManager")
{
}

::android::binder::Status ParkingAssistanceManager::addParkAssistanceListener(
    const android::sp<IParkingAssistanceListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::ParkingAssistanceManager_addParkAssistanceListener);
    addSubscriber(listener);
    return android::binder::Status::ok();
}
::android::binder::Status ParkingAssistanceManager::removeParkAssistanceListener(
    const android::sp<IParkingAssistanceListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::ParkingAssistanceManager_removeParkAssistanceListener);
    removeSubscriber(listener);
    return android::binder::Status::ok();
}

void ParkingAssistanceManager::onCameraEvent(InternalCameraEvent status)
{
    if (status.getEvent() == ECameraEvent::ECameraImageShown) {
        mIsCameraImageActivated = true;
    }
    else if (status.getEvent() == ECameraEvent::ECameraImageHidden) {
        mIsCameraImageActivated = false;
    }
}

void ParkingAssistanceManager::onParkInfo(const std::vector<uint8_t>& data)
{
    MLOGI(LogFuncId::NRVC, LogId::ParkingAssistanceManager_onParkInfo_receive_data);
    if (mIsCameraImageActivated) {
        notifySubscribers([data](android::sp<IParkingAssistanceListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onParkInfo(data);

                MLOGD(LogFuncId::NRVC, LogId::ParkingAssistanceManager_onParkInfo_notifySubscribers,
                      handle);
            }
        });
    }
}

void ParkingAssistanceManager::onStatusPam(const std::vector<uint8_t>& data)
{
    MLOGI(LogFuncId::NRVC, LogId::ParkingAssistanceManager_onStatusPam_receive_data);
    if (mIsCameraImageActivated) {
        notifySubscribers([data](android::sp<IParkingAssistanceListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onStatusPam(data);

                MLOGD(LogFuncId::NRVC,
                      LogId::ParkingAssistanceManager_onStatusPam_notifySubscribers, handle);
            }
        });
    }
}

SubscriptionBase<IParkingAssistanceListener>::NotificationWork
ParkingAssistanceManager::getRegistrationWork()
{
    return {};
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
