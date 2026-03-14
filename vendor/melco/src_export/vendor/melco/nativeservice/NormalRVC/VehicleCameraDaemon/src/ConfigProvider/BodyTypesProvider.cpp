/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BodyTypesProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_BODY_TYPES{"PROXI_BODY_TYPES"};
}  // namespace

BodyTypesProvider::BodyTypesProvider(const vehicleconfig::IVehicleConfigReader& configReader)
    : BaseConfigProvider(PROXI_BODY_TYPES, configReader)
{
}

EBodyTypes BodyTypesProvider::getBodyTypes() { return receiveParameter(); }

EBodyTypes BodyTypesProvider::convertToEnum(uint8_t value) const
{
    MLOGD(LogFuncId::NRVC, LogId::BodyTypesProvider_convertToEnum_value, value);

    EBodyTypes result{EBodyTypes::UNDEFINED};
    EBodyTypes readValue{static_cast<EBodyTypes>(value)};

    switch (readValue) {
    case EBodyTypes::ABSENT:
        [[fallthrough]];
    case EBodyTypes::TYPE_1:
        [[fallthrough]];
    case EBodyTypes::TYPE_2:
        [[fallthrough]];
    case EBodyTypes::TYPE_3:
        [[fallthrough]];
    case EBodyTypes::TYPE_4:
        [[fallthrough]];
    case EBodyTypes::TYPE_5:
        [[fallthrough]];
    case EBodyTypes::TYPE_6:
        [[fallthrough]];
    case EBodyTypes::TYPE_7:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::BodyTypesProvider_convertToEnum_error,
              static_cast<uint8_t>(result));
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
