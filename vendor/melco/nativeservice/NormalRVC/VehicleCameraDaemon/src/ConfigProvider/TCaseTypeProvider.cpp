/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TCaseTypeProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_TCASE_TYPE{"PNET_PROXI_T_CASE_TYPE"};
}

TCaseTypeProvider::TCaseTypeProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_TCASE_TYPE, reader)
{
}

ETCaseType TCaseTypeProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::TCaseTypeProvider_convertToEnum_value, byte);

    ETCaseType result{ETCaseType::UNDEFINED};
    ETCaseType readValue{static_cast<ETCaseType>(byte)};

    switch (readValue) {
    case ETCaseType::NOT_PRESENT:
        [[fallthrough]];
    case ETCaseType::TYPE_1:
        [[fallthrough]];
    case ETCaseType::TYPE_2:
        [[fallthrough]];
    case ETCaseType::TYPE_3:
        [[fallthrough]];
    case ETCaseType::TYPE_4:
        [[fallthrough]];
    case ETCaseType::TYPE_5:
        [[fallthrough]];
    case ETCaseType::TYPE_6:
        [[fallthrough]];
    case ETCaseType::TYPE_7:
        [[fallthrough]];
    case ETCaseType::TYPE_8:
        [[fallthrough]];
    case ETCaseType::TYPE_9:
        [[fallthrough]];
    case ETCaseType::TYPE_10:
        [[fallthrough]];
    case ETCaseType::TYPE_11:
        [[fallthrough]];
    case ETCaseType::TYPE_12:
        [[fallthrough]];
    case ETCaseType::TYPE_13:
        [[fallthrough]];
    case ETCaseType::TYPE_14:
        [[fallthrough]];
    case ETCaseType::TYPE_15:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::TCaseTypeProvider_convertToEnum_error, byte);
        break;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
