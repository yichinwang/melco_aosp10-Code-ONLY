/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TTMModuleProvider.h"
#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>
#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace TTMModuleProvider {

using common::ERR_SUCCESS;
using vehicleconfig::IVehicleConfigReader;

bool isTTMModuleAvailable(const IVehicleConfigReader& reader)
{
    uint8_t value = BED_EXTENDER_ABSENT;
    bool result = false;
    if (ERR_SUCCESS == reader.getByte(PROXI_CAN_NODE_63, value)) {
        if (BED_EXTENDER_PRESENT == value) {
            result = true;
            MLOGD(LogFuncId::NRVC, LogId::TTMModuleProvider_isTTMModuleAvailable_present);
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::TTMModuleProvider_isTTMModuleAvailable_absent);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::TTMModuleProvider_isTTMModuleAvailable_getByte_error);
    }

    return result;
}

}  // namespace TTMModuleProvider

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
