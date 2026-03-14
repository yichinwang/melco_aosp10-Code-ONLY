/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "XwdProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_DRIVE_CONFIGURATION{"PNET_PROXI_DRIVE_CONFIGURATION"};
}

XwdProvider::XwdProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_DRIVE_CONFIGURATION, reader)
{
}

EXwd XwdProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::TCaseTypeProvider_convertToEnum_value, byte);

    EXwd result{EXwd::UNDEFINED};
    EXwd readValue{static_cast<EXwd>(byte)};

    switch (readValue) {
    case EXwd::XWD_2FT:
        [[fallthrough]];
    case EXwd::XWD_2RR:
        [[fallthrough]];
    case EXwd::XWD_ALLWD:
        [[fallthrough]];
    case EXwd::XWD_4WD:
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
