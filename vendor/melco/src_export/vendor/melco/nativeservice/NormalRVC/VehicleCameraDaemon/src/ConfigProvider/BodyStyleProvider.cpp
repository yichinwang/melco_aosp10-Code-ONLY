/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BodyStyleProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_BODY_STYLE{"PNET_PROXI_BODY_STYLE"};
}

BodyStyleProvider::BodyStyleProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_BODY_STYLE, reader)
{
}

EBodyStyle BodyStyleProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::BodyStyleProvider_convertToEnum_value, byte);

    EBodyStyle result{EBodyStyle::UNDEFINED};
    EBodyStyle readValue{static_cast<EBodyStyle>(byte)};

    switch (readValue) {
    case EBodyStyle::BODY_SNA:
        [[fallthrough]];
    case EBodyStyle::BODY_NONE:
        [[fallthrough]];
    case EBodyStyle::BODY_4DS:
        [[fallthrough]];
    case EBodyStyle::BODY_2DS:
        [[fallthrough]];
    case EBodyStyle::BODY_CONV:
        [[fallthrough]];
    case EBodyStyle::BODY_WAGON:
        [[fallthrough]];
    case EBodyStyle::BODY_4DH:
        [[fallthrough]];
    case EBodyStyle::BODY_2DP:
        [[fallthrough]];
    case EBodyStyle::BODY_4DP:
        [[fallthrough]];
    case EBodyStyle::BODY_4DMP:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::BodyStyleProvider_convertToEnum_error, byte);
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
