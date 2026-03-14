/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/DTCManager/DTCNotificationController.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DTCNotificationController::DTCNotificationController(IDTCNotificationSender& sender,
                                                     const IDtcCodeProvider& dtcCodeProvider)
    : mISender{sender}
    , mDTCGeneralEnableStatus{false}
{
    auto dtcCodes = dtcCodeProvider.getDtcCodes();
    for (const auto& dtcCode : dtcCodes) {
        mCachedDTCCodes.insert(std::make_pair(dtcCode, EDTCStatus::RESTORE));
    }
}

bool DTCNotificationController::sendDTCNotification(DtcCode dtcCode, EDTCStatus status)
{
    std::lock_guard<std::mutex> locker{mMutex};

    mCachedDTCCodes[dtcCode] = status;

    bool result = true;
    if (mDTCGeneralEnableStatus)
        result = mISender.sendDTCNotification(dtcCode, status);

    return result;
}

void DTCNotificationController::onDTCGeneralEnableStatusUpdate(bool status)
{
    std::lock_guard<std::mutex> locker{mMutex};
    if (status && !mDTCGeneralEnableStatus) {
        notifyAboutAll();
    }
    mDTCGeneralEnableStatus = status;
}

void DTCNotificationController::onDTCClearRequest()
{
    std::lock_guard<std::mutex> locker{mMutex};

    if (mDTCGeneralEnableStatus) {
        notifyAboutAll();
    }
}

void DTCNotificationController::notifyAboutAll()
{
    for (const auto& dtcCode : mCachedDTCCodes) {
        mISender.sendDTCNotification(dtcCode.first, dtcCode.second);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
