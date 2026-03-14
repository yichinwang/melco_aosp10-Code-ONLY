/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DualRearWheelsPresentProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_DUAL_REAR_WHEELS_PRESENT{"PROXI_DUAL_REAR_WHEELS_PRESENT"};
}

DualRearWheelsPresentProvider::DualRearWheelsPresentProvider(
    const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_DUAL_REAR_WHEELS_PRESENT, reader)
{
}

EDuallyPrsnt DualRearWheelsPresentProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::DualRearWheelsPresentProvider_convertToEnum_value, byte);

    EDuallyPrsnt result{EDuallyPrsnt::UNDEFINED};
    EDuallyPrsnt readValue{static_cast<EDuallyPrsnt>(byte)};

    switch (readValue) {
    case EDuallyPrsnt::NOT_PRESENT:
        [[fallthrough]];
    case EDuallyPrsnt::PRESENT:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::DualRearWheelsPresentProvider_convertToEnum_error, byte);
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
