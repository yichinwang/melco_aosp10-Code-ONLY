/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RadioDisplayTypeProvider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_RADIO_DIPSLAY_TYPE{"PROXI_RADIO_DISPLAY_TYPE"};
}

RadioDisplayTypeProvider::RadioDisplayTypeProvider(
    const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_RADIO_DIPSLAY_TYPE, reader)
{
}

ERadioDisplayType RadioDisplayTypeProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::RadioDisplayTypeProvider_convertToEnum_value, byte);

    ERadioDisplayType convertedValue{ERadioDisplayType::UNDEFINED};
    switch (static_cast<ERadioDisplayType>(byte)) {
    case ERadioDisplayType::ABSENT:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_1:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_2:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_3:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_4:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_5:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_6:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_7:
        [[fallthrough]];
    case ERadioDisplayType::TYPE_8:
        convertedValue = static_cast<ERadioDisplayType>(byte);
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::RadioDisplayTypeProvider_convertToEnum_error, byte);
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
