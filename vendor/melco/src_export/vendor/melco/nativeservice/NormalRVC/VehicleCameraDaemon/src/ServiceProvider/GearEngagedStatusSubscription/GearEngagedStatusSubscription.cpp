/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GearEngagedStatusSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

GearEngagedStatusSubscription::GearEngagedStatusSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "GearEngagedStatusSubscription")
    , mGearEngagedStatus{IGearEngagedStatusListenerExt::SNA}
{
}

SubscriptionBase<IGearEngagedStatusListenerExt>::NotificationWork
GearEngagedStatusSubscription::getRegistrationWork()
{
    int gearEngagedSts = mGearEngagedStatus;
    MLOGI(LogFuncId::NRVC, LogId::GearEngagedStatusSubscription_getRegistrationWork,
          gearEngagedSts);
    return [gearEngagedSts](::android::sp<IGearEngagedStatusListenerExt>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onGearEngagedStatusChanged(gearEngagedSts);
            MLOGD(LogFuncId::NRVC, LogId::GearEngagedStatusSubscription_onGearEngagedStatusChanged,
                  handle, static_cast<int32_t>(gearEngagedSts));
        }
    };
}

void GearEngagedStatusSubscription::onGearEngagedStatusChanged(
    EGearEngagedForDisplayStatus gearEngagedStatus)
{
    bool processed{true};
    int status{};

    switch (gearEngagedStatus) {
    case EGearEngagedForDisplayStatus::INITIALIZE:
        status = IGearEngagedStatusListenerExt::INITIALIZE;
        break;
    case EGearEngagedForDisplayStatus::GEAR_1:
        status = IGearEngagedStatusListenerExt::GEAR_1;
        break;
    case EGearEngagedForDisplayStatus::GEAR_2:
        status = IGearEngagedStatusListenerExt::GEAR_2;
        break;
    case EGearEngagedForDisplayStatus::GEAR_3:
        status = IGearEngagedStatusListenerExt::GEAR_3;
        break;
    case EGearEngagedForDisplayStatus::GEAR_4:
        status = IGearEngagedStatusListenerExt::GEAR_4;
        break;
    case EGearEngagedForDisplayStatus::GEAR_5:
        status = IGearEngagedStatusListenerExt::GEAR_5;
        break;
    case EGearEngagedForDisplayStatus::GEAR_6:
        status = IGearEngagedStatusListenerExt::GEAR_6;
        break;
    case EGearEngagedForDisplayStatus::GEAR_7:
        status = IGearEngagedStatusListenerExt::GEAR_7;
        break;
    case EGearEngagedForDisplayStatus::GEAR_8:
        status = IGearEngagedStatusListenerExt::GEAR_8;
        break;
    case EGearEngagedForDisplayStatus::GEAR_9:
        status = IGearEngagedStatusListenerExt::GEAR_9;
        break;
    case EGearEngagedForDisplayStatus::P:
        status = IGearEngagedStatusListenerExt::P;
        break;
    case EGearEngagedForDisplayStatus::N:
        status = IGearEngagedStatusListenerExt::N;
        break;
    case EGearEngagedForDisplayStatus::R:
        status = IGearEngagedStatusListenerExt::R;
        break;
    case EGearEngagedForDisplayStatus::D:
        status = IGearEngagedStatusListenerExt::D;
        break;
    case EGearEngagedForDisplayStatus::L:
        status = IGearEngagedStatusListenerExt::L;
        break;
    case EGearEngagedForDisplayStatus::M:
        status = IGearEngagedStatusListenerExt::M;
        break;
    case EGearEngagedForDisplayStatus::S:
        status = IGearEngagedStatusListenerExt::S;
        break;
    case EGearEngagedForDisplayStatus::SNA:
        status = IGearEngagedStatusListenerExt::SNA;
        break;
    default:
        processed = false;
        break;
    }

    if (processed) {
        mGearEngagedStatus = status;
        notifySubscribers(
            [status, processed](::android::sp<IGearEngagedStatusListenerExt>& listener) {
                int32_t handle = 0;
                if (getSubscriberHandle(listener, handle)) {
                    if (processed) {
                        listener->onGearEngagedStatusChanged(status);
                        MLOGD(LogFuncId::NRVC,
                              LogId::GearEngagedStatusSubscription_onGearEngagedStatusChanged,
                              handle, static_cast<int32_t>(status));
                    }
                }
            });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
