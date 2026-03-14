/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleProviderForIntValue.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleProviderForIntValue::VehicleProviderForIntValue(
    const std::string& proxiDestination,
    const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(proxiDestination, reader)
{
}

uint8_t VehicleProviderForIntValue::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::VehicleProviderForIntValue_convertToEnum_value,
          getConfigKey().c_str(), byte);

    return byte;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
