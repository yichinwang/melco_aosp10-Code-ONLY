/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/DTCManager/LvdsErrorHandler.h"
#include "Base/EDTCStatus.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

LvdsErrorHandler::LvdsErrorHandler(IDTCNotificationSender& dtcNotificationSender,
                                   const IDtcCodeProvider& dtcCodeProvider)
    : mDtcNotificationSender{dtcNotificationSender}
    , mDtcCodeProvider{dtcCodeProvider}
    , mSystemStatuses{0}
{
}

void LvdsErrorHandler::onExternalErrorStatus(bool status)
{
    if (mSystemStatuses.test(EExternalStatus) != status) {
        mSystemStatuses.set(EExternalStatus, status);

        MLOGD(LogFuncId::NRVC, LvdsErrorHandler_onExternalErrorStatus,
              static_cast<uint8_t>(status));

        const DtcCode dtcCode = mDtcCodeProvider.getDtcCode(FailureDetectionType::ExternalError);
        if (dtcCode.isValid()) {
            mDtcNotificationSender.sendDTCNotification(dtcCode, status ? EDTCStatus::OCCUR
                                                                       : EDTCStatus::RESTORE);
        }
    }
}

void LvdsErrorHandler::onInternalErrorStatus(bool status)
{
    if (mSystemStatuses.test(EInternalStatus) != status) {
        mSystemStatuses.set(EInternalStatus, status);

        MLOGD(LogFuncId::NRVC, LvdsErrorHandler_onInternalErrorStatus,
              static_cast<uint8_t>(status));

        const DtcCode dtcCode = mDtcCodeProvider.getDtcCode(FailureDetectionType::InternalError);
        if (dtcCode.isValid()) {
            mDtcNotificationSender.sendDTCNotification(dtcCode, status ? EDTCStatus::OCCUR
                                                                       : EDTCStatus::RESTORE);
        }
    }
}

void LvdsErrorHandler::onCommunicationsTimeout(bool status)
{
    if (mSystemStatuses.test(ETimeoutStatus) != status) {
        mSystemStatuses.set(ETimeoutStatus, status);

        MLOGD(LogFuncId::NRVC, LvdsErrorHandler_onCommunicationsTimeout,
              static_cast<uint8_t>(status));

        const DtcCode dtcCode = mDtcCodeProvider.getDtcCode(FailureDetectionType::Timeout);
        if (dtcCode.isValid()) {
            mDtcNotificationSender.sendDTCNotification(dtcCode, status ? EDTCStatus::OCCUR
                                                                       : EDTCStatus::RESTORE);
        }
    }
}
