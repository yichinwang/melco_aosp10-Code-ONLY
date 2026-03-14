/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanArchTypeProvider.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::ERR_SUCCESS;

namespace cfg {
const std::string CAN_ARCHI_CONFIG_KEY("CAN_ARCHI");
}  // namespace cfg

CanArchTypeProvider::CanArchTypeProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(cfg::CAN_ARCHI_CONFIG_KEY, reader)
{
}

ECanArchType CanArchTypeProvider::getCanArchType() { return receiveParameter(); }

ECanArchType CanArchTypeProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::CanArchTypeProvider_convertToEnum_value, byte);

    ECanArchType result{ECanArchType::AtlLo};
    ECanArchType readValue{static_cast<ECanArchType>(byte)};

    switch (readValue) {
    case ECanArchType::AtlLo:
        [[fallthrough]];
    case ECanArchType::AtlMi:
        [[fallthrough]];
    case ECanArchType::AtlHi:
        [[fallthrough]];
    case ECanArchType::PNET:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::CanArchTypeProvider_convertToEnum_settingDefaulCanAcrhType,
              static_cast<uint8_t>(result));
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
