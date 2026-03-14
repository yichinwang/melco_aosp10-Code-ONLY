/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OffRoadProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_OFF_ROAD_CAPABLE{"PNET_PROXI_OFF_ROAD_CAPABLE"};
}

OffRoadProvider::OffRoadProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_OFF_ROAD_CAPABLE, reader)
{
}

EOffRoad OffRoadProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::OffRoadProvider_convertToEnum_value, byte);

    EOffRoad result{EOffRoad::UNDEFINED};
    EOffRoad readValue{static_cast<EOffRoad>(byte)};

    switch (readValue) {
    case EOffRoad::NOT_PRESENT:
        [[fallthrough]];
    case EOffRoad::PRESENT:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::OffRoadProvider_convertToEnum_error, byte);
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
