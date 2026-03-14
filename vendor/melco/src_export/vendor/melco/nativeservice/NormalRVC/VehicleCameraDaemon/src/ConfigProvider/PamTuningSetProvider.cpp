/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PamTuningSetProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_PAM_TUNING_SET{"PROXI_PAM_TUNING_SET"};
}

PamTuningSetProvider::PamTuningSetProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_PAM_TUNING_SET, reader)
{
}

EPamTuningSet PamTuningSetProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::PamTuningSetProvider_convertToEnum_value, byte);

    EPamTuningSet result{EPamTuningSet::UNDEFINED};
    EPamTuningSet readValue{static_cast<EPamTuningSet>(byte)};

    switch (readValue) {
    case EPamTuningSet::NONE:
        [[fallthrough]];
    case EPamTuningSet::BASE:
        [[fallthrough]];
    case EPamTuningSet::REBEL:
        [[fallthrough]];
    case EPamTuningSet::TRX:
        [[fallthrough]];
    case EPamTuningSet::TUNGSTEN:
        [[fallthrough]];
    case EPamTuningSet::BIG_HORN_LONE_STAR:
        [[fallthrough]];
    case EPamTuningSet::REPB_BEV:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::PamTuningSetProvider_convertToEnum_error, byte);
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
