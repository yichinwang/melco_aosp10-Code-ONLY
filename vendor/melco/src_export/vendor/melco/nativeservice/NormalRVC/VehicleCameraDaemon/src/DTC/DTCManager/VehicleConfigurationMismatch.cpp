/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigurationMismatch.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
// Display high resolution
const Resolution HIGH_RESOLUTION{1920, 1200};

// Display low resolution
const Resolution LOW_RESOLUTION{1024, 768};

}  // namespace

VehicleConfigurationMismatch::VehicleConfigurationMismatch(
    const IDisplayInfoProvider& displayInfoProvider,
    const ERadioDisplayType radioDisplayType)
    : mIsVehicleConfigurationMatch{false}
{
    MLOGD(LogFuncId::NRVC, LogId::VehicleConfigurationMismatch_ctor);

    Resolution resolution;

    if (!displayInfoProvider.getDisplayResolution(resolution)) {
        MLOGW(LogFuncId::NRVC,
              LogId::VehicleConfigurationMismatch_ctor_failed_to_get_display_resolution);
    }
    else {
        switch (radioDisplayType) {
        case ERadioDisplayType::TYPE_3:
            mIsVehicleConfigurationMatch = resolution == HIGH_RESOLUTION;
            MLOGD(LogFuncId::NRVC,
                  LogId::VehicleConfigurationMismatch_ctor_vehicle_config_with_high_resolution,
                  mIsVehicleConfigurationMatch);
            break;
        case ERadioDisplayType::TYPE_2:
            mIsVehicleConfigurationMatch = resolution == LOW_RESOLUTION;
            MLOGD(LogFuncId::NRVC,
                  LogId::VehicleConfigurationMismatch_ctor_vehicle_config_with_low_resolution,
                  mIsVehicleConfigurationMatch);
            break;
        default:
            MLOGW(LogFuncId::NRVC,
                  LogId::
                      VehicleConfigurationMismatch_ctor_Radio_Display_Type_is_not_TYPE_3_or_TYPE_2);
            break;
        }
    }
}

bool VehicleConfigurationMismatch::isVehicleConfigurationMatch() const
{
    return mIsVehicleConfigurationMatch;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
