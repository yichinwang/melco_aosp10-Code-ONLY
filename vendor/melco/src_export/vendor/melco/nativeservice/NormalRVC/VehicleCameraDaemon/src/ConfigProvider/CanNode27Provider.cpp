/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanNode27Provider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_CAN_NODE_27{"PROXI_CAN_NODE_27"};
}

CanNode27Provider::CanNode27Provider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_CAN_NODE_27, reader)
{
}

AirSuspensionValidity CanNode27Provider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::CanNode27Provider_convertToEnum_value, byte);

    AirSuspensionValidity convertedValue{AirSuspensionValidity::UNDEFINED};
    switch (static_cast<AirSuspensionValidity>(byte)) {
    case AirSuspensionValidity::PRESENT:
        convertedValue = AirSuspensionValidity::PRESENT;
        break;
    case AirSuspensionValidity::ABSENT:
        convertedValue = AirSuspensionValidity::ABSENT;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::CanNode27Provider_convertToEnum_error, byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com