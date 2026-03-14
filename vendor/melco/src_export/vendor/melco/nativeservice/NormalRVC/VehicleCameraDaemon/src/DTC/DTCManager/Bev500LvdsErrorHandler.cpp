/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Bev500LvdsErrorHandler.h"
#include "Base/EDTCStatus.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

Bev500LvdsErrorHandler::Bev500LvdsErrorHandler(IDTCNotificationSender& dtcNotificationSender,
                                               const IDtcCodeProvider& dtcCodeProvider)
    : mDtcNotificationSender{dtcNotificationSender}
    , mDtcCodeProvider{dtcCodeProvider}
    , mSystemStatuses{0}
{
}

void Bev500LvdsErrorHandler::onGeneralSignalFailure()
{
    bool generalFailure = mSystemStatuses.any();
    if (mGeneralSignalFailure != generalFailure) {
        mGeneralSignalFailure = generalFailure;

        MLOGD(LogFuncId::NRVC, Bev500LvdsErrorHandler_onGeneralSignalFailure,
              static_cast<uint8_t>(generalFailure));

        const DtcCode dtcCode =
            mDtcCodeProvider.getDtcCode(FailureDetectionType::GeneralSignalFailure);
        if (dtcCode.isValid()) {
            mDtcNotificationSender.sendDTCNotification(
                dtcCode, generalFailure ? EDTCStatus::OCCUR : EDTCStatus::RESTORE);
        }
    }
}

void Bev500LvdsErrorHandler::onInternalErrorStatus(bool status)
{
    if (mSystemStatuses.test(EInternalStatus) != status) {
        mSystemStatuses.set(EInternalStatus, status);
        onGeneralSignalFailure();
    }
}

void Bev500LvdsErrorHandler::onExternalErrorStatus(bool status)
{
    if (mSystemStatuses.test(EExternalStatus) != status) {
        mSystemStatuses.set(EExternalStatus, status);
        onGeneralSignalFailure();
    }
}

void Bev500LvdsErrorHandler::onCommunicationsTimeout(bool status)
{
    if (mSystemStatuses.test(ETimeoutStatus) != status) {
        mSystemStatuses.set(ETimeoutStatus, status);
        onGeneralSignalFailure();
    }
}
