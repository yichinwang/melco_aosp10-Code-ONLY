/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WheelBaseLengthProvider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PNET_PROXI_WHEEL_BASE_LENGTH{"PNET_PROXI_WHEEL_BASE_LENGTH"};
}

WheelBaseLengthProvider::WheelBaseLengthProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PNET_PROXI_WHEEL_BASE_LENGTH, reader)
{
}

EWhlBaseLength WheelBaseLengthProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::WheelBaseLengthProvider_convertToEnum_value, byte);

    EWhlBaseLength convertedValue{EWhlBaseLength::UNDEFINED};
    switch (static_cast<EWhlBaseLength>(byte)) {
    case EWhlBaseLength::NotUsed:
        convertedValue = EWhlBaseLength::NotUsed;
        break;
    case EWhlBaseLength::Length1:
        convertedValue = EWhlBaseLength::Length1;
        break;
    case EWhlBaseLength::Length2:
        convertedValue = EWhlBaseLength::Length2;
        break;
    case EWhlBaseLength::Length3:
        convertedValue = EWhlBaseLength::Length3;
        break;
    case EWhlBaseLength::Length4:
        convertedValue = EWhlBaseLength::Length4;
        break;
    case EWhlBaseLength::Length5:
        convertedValue = EWhlBaseLength::Length5;
        break;
    case EWhlBaseLength::Length6:
        convertedValue = EWhlBaseLength::Length6;
        break;
    case EWhlBaseLength::Length7:
        convertedValue = EWhlBaseLength::Length7;
        break;
    case EWhlBaseLength::Length8:
        convertedValue = EWhlBaseLength::Length8;
        break;
    case EWhlBaseLength::Length9:
        convertedValue = EWhlBaseLength::Length9;
        break;
    case EWhlBaseLength::Length10:
        convertedValue = EWhlBaseLength::Length10;
        break;
    case EWhlBaseLength::Length11:
        convertedValue = EWhlBaseLength::Length11;
        break;
    case EWhlBaseLength::Length12:
        convertedValue = EWhlBaseLength::Length12;
        break;
    case EWhlBaseLength::Length13:
        convertedValue = EWhlBaseLength::Length13;
        break;
    case EWhlBaseLength::Length14:
        convertedValue = EWhlBaseLength::Length14;
        break;
    case EWhlBaseLength::Length15:
        convertedValue = EWhlBaseLength::Length15;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::WheelBaseLengthProvider_convertToEnum_error, byte);
    }

    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
