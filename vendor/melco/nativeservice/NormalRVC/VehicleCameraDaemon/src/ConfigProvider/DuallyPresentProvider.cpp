/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DuallyPresentProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_DRW{"PNET_PROXI_DUAL_REAR_WHEEL_DRW_VEHICLE_PRESENT"};
}

DuallyPresentProvider::DuallyPresentProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_DRW, reader)
{
}

EDuallyPrsnt DuallyPresentProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::DuallyPresentProvider_convertToEnum_value, byte);

    EDuallyPrsnt result{EDuallyPrsnt::UNDEFINED};
    EDuallyPrsnt readValue{static_cast<EDuallyPrsnt>(byte)};

    switch (readValue) {
    case EDuallyPrsnt::NOT_PRESENT:
        [[fallthrough]];
    case EDuallyPrsnt::PRESENT:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::DuallyPresentProvider_convertToEnum_error, byte);
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
