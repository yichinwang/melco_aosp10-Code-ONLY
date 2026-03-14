/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AirSuspensionValidityProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PNET_PROXI_ASCM{"PNET_PROXI_ASCM"};
}

AirSuspensionValidityProvider::AirSuspensionValidityProvider(
    const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PNET_PROXI_ASCM, reader)
{
}

AirSuspensionValidity AirSuspensionValidityProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::AirSuspensionValidityProvider_convertToEnum_value, byte);

    AirSuspensionValidity convertedValue{AirSuspensionValidity::UNDEFINED};
    switch (static_cast<AirSuspensionValidity>(byte)) {
    case AirSuspensionValidity::PRESENT:
        convertedValue = AirSuspensionValidity::PRESENT;
        break;
    case AirSuspensionValidity::ABSENT:
        convertedValue = AirSuspensionValidity::ABSENT;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::AirSuspensionValidityProvider_convertToEnum_error, byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
