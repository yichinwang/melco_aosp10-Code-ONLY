/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerRaw.h"
#include "SetRequest.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

bool CanSignalRangeCheckerRaw::validate(const common::SetRequest& setRequest,
                                        const CanSignalConfig&) const
{
    const bool result = setRequest.mType == common::ParamType::TYPE_RAW;
    if (!result) {
        MLOGW(LogFuncId::VID, LogId::CanSignalRangeCheckerRaw_wrongType,
              paramTypeToString(setRequest.mType));
    }
    return result;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
