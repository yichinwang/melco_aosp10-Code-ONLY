/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PAFeatureProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

PAFeatureProvider::PAFeatureProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_CAN_NODE_24, reader)
{
}

EPAFeature PAFeatureProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::PAFeatureProvider_convertToEnum_value, byte);

    EPAFeature convertedValue{EPAFeature::UNDEFINED};
    EPAFeature result = static_cast<EPAFeature>(byte);
    switch (result) {
    case EPAFeature::DISABLED:
        [[fallthrough]];
    case EPAFeature::ENABLED:
        convertedValue = result;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::PAFeatureProvider_convertToEnum_error, byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
