/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SteeringRatioRackPinionTypeProvider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_STEERING_RATIO_RACK_PINION_TYPE{"PROXI_STEERING_RATIO_RACK_PINION_TYPE"};
}  // namespace

SteeringRatioRackPinionTypeProvider::SteeringRatioRackPinionTypeProvider(
    const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_STEERING_RATIO_RACK_PINION_TYPE, reader)
{
}

SteeringRatioRackPinionType SteeringRatioRackPinionTypeProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::SteeringRatioRackPinionTypeProvider_convertToEnum_value, byte);

    SteeringRatioRackPinionType convertedValue{SteeringRatioRackPinionType::UNDEFINED};
    switch (static_cast<SteeringRatioRackPinionType>(byte)) {
    case SteeringRatioRackPinionType::TYPE_1:
        convertedValue = SteeringRatioRackPinionType::TYPE_1;
        break;
    case SteeringRatioRackPinionType::TYPE_2:
        convertedValue = SteeringRatioRackPinionType::TYPE_2;
        break;
    case SteeringRatioRackPinionType::TYPE_3:
        convertedValue = SteeringRatioRackPinionType::TYPE_3;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::SteeringRatioRackPinionTypeProvider_convertToEnum_error,
              byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com