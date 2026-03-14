/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigMismatchDetector.h"
#include "Base/EDTCStatus.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

VehicleConfigMismatchDetector::VehicleConfigMismatchDetector(
    IDTCNotificationSender& dtcNotificationSender,
    IDtcCodeProvider& dtcCodeProvider,
    std::weak_ptr<IVehicleConfigurationMismatch> vehicleConfigurationMismatch)
    : mDTCNotificationSender{dtcNotificationSender}
    , mDtcCodeProvider(dtcCodeProvider)
    , mVehicleConfigurationMismatch{vehicleConfigurationMismatch}
{
}

void VehicleConfigMismatchDetector::detectVehicleConfigurationMismatch()
{
    auto vehicleConfigMismatch = mVehicleConfigurationMismatch.lock();
    bool isVehicleConfigMatch =
        vehicleConfigMismatch ? vehicleConfigMismatch->isVehicleConfigurationMatch() : false;
    if (isVehicleConfigMatch) {
        MLOGD(
            LogFuncId::NRVC,
            LogId::
                VehicleConfigMismatchDetector_detectVehicleConfigurationMismatch_ConfigurationMismatchRestore);
        mDTCNotificationSender.sendDTCNotification(
            mDtcCodeProvider.getDtcCode(FailureDetectionType::Misconfiguration),
            EDTCStatus::RESTORE);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                VehicleConfigMismatchDetector_detectVehicleConfigurationMismatch_ConfigurationMismatchOccur);
        mDTCNotificationSender.sendDTCNotification(
            mDtcCodeProvider.getDtcCode(FailureDetectionType::Misconfiguration), EDTCStatus::OCCUR);
    }
}
