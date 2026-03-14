
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChassisTypeProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_CHASSIS_TYPE{"PNET_PROXI_CHASSIS_TYPE"};
}

ChassisTypeProvider::ChassisTypeProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_CHASSIS_TYPE, reader)
{
}

uint8_t ChassisTypeProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::ChassisTypeProvider_convertToEnum_value, byte);

    uint8_t result{CHASSIS_TYPE_SNA};
    if (byte < CHASSIS_TYPE_SNA) {
        result = byte;
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
