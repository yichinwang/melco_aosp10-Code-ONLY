/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SteeringCFactorProvider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PNET_PROXI_STEERING_C_FACTOR{"PNET_PROXI_STEERING_C_FACTOR"};
}  // namespace

SteeringCFactorProvider::SteeringCFactorProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PNET_PROXI_STEERING_C_FACTOR, reader)
{
}

SteeringRatioRackPinionType SteeringCFactorProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::SteeringCFactorProvider_convertToEnum_value, byte);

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
        MLOGW(LogFuncId::NRVC, LogId::SteeringCFactorProvider_convertToEnum_error, byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com