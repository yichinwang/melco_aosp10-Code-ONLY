/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftLeverPositionSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

namespace {
const std::map<EShiftLeverPosition, int> SHIFT_TO_ISHIFT_LISTENER_EXT = {
    {EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE,
     IShiftLeverPositionListenerExt::NO_SELECTION_ACTIVE_OR_AVAILABLE},
    {EShiftLeverPosition::PARK, IShiftLeverPositionListenerExt::PARK},
    {EShiftLeverPosition::REVERSE, IShiftLeverPositionListenerExt::REVERSE},
    {EShiftLeverPosition::NEUTRAL, IShiftLeverPositionListenerExt::NEUTRAL},
    {EShiftLeverPosition::DRIVE, IShiftLeverPositionListenerExt::DRIVE},
    {EShiftLeverPosition::LOW, IShiftLeverPositionListenerExt::LOW},
    {EShiftLeverPosition::TIP_AUTOSTICK, IShiftLeverPositionListenerExt::TIP_AUTOSTICK},
    {EShiftLeverPosition::PLUS, IShiftLeverPositionListenerExt::PLUS},
    {EShiftLeverPosition::MINUS, IShiftLeverPositionListenerExt::MINUS},
    {EShiftLeverPosition::SPORT, IShiftLeverPositionListenerExt::SPORT},
    {EShiftLeverPosition::SNA, IShiftLeverPositionListenerExt::SNA}};
}  // namespace

ShiftLeverPositionSubscription::ShiftLeverPositionSubscription(
    std::shared_ptr<IDispatcher> dispatcher)
    : SubscriptionBase(dispatcher, "ShiftLeverPositionSubscription")
    , mIShiftLeverPosition{IShiftLeverPositionListenerExt::SNA}
{
}

SubscriptionBase<IShiftLeverPositionListenerExt>::NotificationWork
ShiftLeverPositionSubscription::getRegistrationWork()
{
    int iShiftPos = mIShiftLeverPosition;
    MLOGI(LogFuncId::NRVC, LogId::ShiftLeverPositionSubscription_getRegistrationWork, iShiftPos);
    return [iShiftPos](::android::sp<IShiftLeverPositionListenerExt>& listener) {
        int32_t handle = 0;
        if (getSubscriberHandle(listener, handle)) {
            listener->onShiftLeverPositionChanged(iShiftPos);
            MLOGD(
                LogFuncId::NRVC,
                LogId::
                    ShiftLeverPositionSubscription_getRegistrationWork_notificationWork_is_completed,
                handle, static_cast<int32_t>(iShiftPos));
        }
    };
}

void ShiftLeverPositionSubscription::onShiftLeverPositionNotified(
    EShiftLeverPosition shiftLeverPosition)
{
    int iShiftPos{};
    bool processed = convertShiftLeverToIShiftListenerExt(shiftLeverPosition, iShiftPos);
    if (processed) {
        mIShiftLeverPosition = iShiftPos;
        MLOGD(
            LogFuncId::NRVC,
            LogId::
                ShiftLeverPositionSubscription_onShiftLeverPositionChanged_notificationWork_is_started,
            static_cast<int32_t>(iShiftPos));
        notifySubscribers([iShiftPos](::android::sp<IShiftLeverPositionListenerExt>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onShiftLeverPositionChanged(iShiftPos);
                MLOGD(
                    LogFuncId::NRVC,
                    LogId::
                        ShiftLeverPositionSubscription_onShiftLeverPositionChanged_notificationWork_is_completed,
                    handle, static_cast<int32_t>(iShiftPos));
            }
        });
    }
}

bool ShiftLeverPositionSubscription::convertShiftLeverToIShiftListenerExt(
    EShiftLeverPosition shiftPosition,
    int& converted)
{
    bool isConverted{false};
    auto iterator = SHIFT_TO_ISHIFT_LISTENER_EXT.find(shiftPosition);

    if (iterator != SHIFT_TO_ISHIFT_LISTENER_EXT.end()) {
        isConverted = true;
        converted = iterator->second;
    }

    return isConverted;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
