/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WheelbaseProvider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_WHEELBASE{"PROXI_WHEELBASE"};
}

WheelbaseProvider::WheelbaseProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_WHEELBASE, reader)
{
}

Wheelbase WheelbaseProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::WheelbaseProvider_convertToEnum_value, byte);

    Wheelbase convertedValue{Wheelbase::UNDEFINED};
    switch (static_cast<Wheelbase>(byte)) {
    case Wheelbase::INVALID:
        convertedValue = Wheelbase::INVALID;
        break;
    case Wheelbase::TYPE_1:
        convertedValue = Wheelbase::TYPE_1;
        break;
    case Wheelbase::TYPE_2:
        convertedValue = Wheelbase::TYPE_2;
        break;
    case Wheelbase::TYPE_3:
        convertedValue = Wheelbase::TYPE_3;
        break;
    case Wheelbase::TYPE_4:
        convertedValue = Wheelbase::TYPE_4;
        break;
    case Wheelbase::TYPE_5:
        convertedValue = Wheelbase::TYPE_5;
        break;
    case Wheelbase::TYPE_6:
        convertedValue = Wheelbase::TYPE_6;
        break;
    case Wheelbase::TYPE_7:
        convertedValue = Wheelbase::TYPE_7;
        break;
    case Wheelbase::TYPE_8:
        convertedValue = Wheelbase::TYPE_8;
        break;
    case Wheelbase::TYPE_9:
        convertedValue = Wheelbase::TYPE_9;
        break;
    case Wheelbase::TYPE_10:
        convertedValue = Wheelbase::TYPE_10;
        break;
    case Wheelbase::TYPE_11:
        convertedValue = Wheelbase::TYPE_11;
        break;
    case Wheelbase::TYPE_12:
        convertedValue = Wheelbase::TYPE_12;
        break;
    case Wheelbase::TYPE_13:
        convertedValue = Wheelbase::TYPE_13;
        break;
    case Wheelbase::TYPE_14:
        convertedValue = Wheelbase::TYPE_14;
        break;
    case Wheelbase::TYPE_15:
        convertedValue = Wheelbase::TYPE_15;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::WheelbaseProvider_convertToEnum_error, byte);
        break;
    }
    return convertedValue;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com