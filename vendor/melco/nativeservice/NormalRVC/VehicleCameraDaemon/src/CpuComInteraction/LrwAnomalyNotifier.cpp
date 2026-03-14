/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LrwAnomalyNotifier.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace {
const uint16_t STEERING_ANGLE_SNA = 65535;
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

LrwAnomalyNotifier::LrwAnomalyNotifier(IDTCNotificationSender& dtcNotificationSender,
                                       const IDtcCodeProvider& dtcCodeProvider)
    : mDtcNotificationSender{dtcNotificationSender}
    , mDtcCodeProvider{dtcCodeProvider}
{
}

void LrwAnomalyNotifier::processStatus()
{
    DtcCode dtcCode = mDtcCodeProvider.getDtcCode(FailureDetectionType::LrwAnomaly);

    if (mCurrentSteringAngle == STEERING_ANGLE_SNA && mIsIgnActive) {
        if (dtcCode.isValid()) {
            mCurrentDTCStatus = EDTCStatus::OCCUR;
            mDtcNotificationSender.sendDTCNotification(dtcCode, EDTCStatus::OCCUR);
        }
    }
    else if (mCurrentDTCStatus == EDTCStatus::OCCUR && mCurrentSteringAngle != STEERING_ANGLE_SNA) {
        if (dtcCode.isValid()) {
            mCurrentDTCStatus = EDTCStatus::RESTORE;
            mDtcNotificationSender.sendDTCNotification(dtcCode, EDTCStatus::RESTORE);
        }
    }
}

void LrwAnomalyNotifier::onSteeringAngleNotified(uint16_t steeringAngleValue)
{
    if (steeringAngleValue != mCurrentSteringAngle) {
        mCurrentSteringAngle = steeringAngleValue;
        processStatus();
    }
}

void LrwAnomalyNotifier::onIgnStatusChanged(bool isIgnActive)
{
    if (mIsIgnActive != isIgnActive) {
        mIsIgnActive = isIgnActive;
        processStatus();
    }
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
