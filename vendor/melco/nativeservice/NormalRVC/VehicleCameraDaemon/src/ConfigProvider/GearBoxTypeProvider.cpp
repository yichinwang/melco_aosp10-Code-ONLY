/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GearBoxTypeProvider.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace cfg {
const std::string NRVC_GEARBOX_TYPE("PROXI_GEAR_BOX_TYPE");
}  // namespace cfg

GearBoxTypeProvider::GearBoxTypeProvider(const vehicleconfig::IVehicleConfigReader& configReader)
    : BaseConfigProvider(cfg::NRVC_GEARBOX_TYPE, configReader)
{
}

GearBoxType GearBoxTypeProvider::getGearBoxType()
{
    auto result = receiveParameter();

    MLOGD(LogFuncId::NRVC, LogId::GearBoxTypeProvider_getGearBoxType, static_cast<uint8_t>(result));

    return result;
}

bool GearBoxTypeProvider::isManualTransmission()
{
    auto result = receiveParameter();

    return result == GearBoxType::GB_MTX;
}

GearBoxType GearBoxTypeProvider::convertToEnum(uint8_t value) const
{
    GearBoxType gearBoxType{GearBoxType::GB_UNDEFINED};

    switch (static_cast<GearBoxType>(value)) {
    case GearBoxType::GB_NOT_VALID:
        [[fallthrough]];
    case GearBoxType::GB_MTX:
        [[fallthrough]];
    case GearBoxType::GB_MTA:
        [[fallthrough]];
    case GearBoxType::GB_DDCT:
        [[fallthrough]];
    case GearBoxType::GB_ATX:
        gearBoxType = static_cast<GearBoxType>(value);
        break;
    default:
        MLOGD(LogFuncId::NRVC, LogId::GearBoxTypeProvider_convertToEnum_Wrong_gear_box_type, value);
    }

    return gearBoxType;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
