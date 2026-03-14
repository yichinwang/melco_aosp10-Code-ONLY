/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTVFeatureProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DTVFeatureProvider::DTVFeatureProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_DTV_FEATURE, reader)
{
}

EDtvFeature DTVFeatureProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::DTVFeatureProvider_convertToEnum_value, byte);

    EDtvFeature convertedValue{EDtvFeature::UNDEFINED};
    EDtvFeature result = static_cast<EDtvFeature>(byte);
    switch (result) {
    case EDtvFeature::DISABLED:
        [[fallthrough]];
    case EDtvFeature::ENABLED:
        convertedValue = result;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::DTVFeatureProvider_convertToEnum_error, byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
