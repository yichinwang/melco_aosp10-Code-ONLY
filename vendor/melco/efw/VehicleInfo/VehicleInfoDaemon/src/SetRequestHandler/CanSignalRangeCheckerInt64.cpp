/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerInt64.h"
#include "CanSignalConfig.h"
#include "DataPacker.h"
#include "SetRequest.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CanSignalRangeCheckerInt64::CanSignalRangeCheckerInt64(IDataPacker& dataPacker)
    : mDataPacker{dataPacker}
{
}

bool CanSignalRangeCheckerInt64::validate(const common::SetRequest& setRequest,
                                          const CanSignalConfig& config) const
{
    using common::ParamType;
    bool result = false;
    if (ParamType::TYPE_INT64 != setRequest.mType) {
        MLOGW(LogFuncId::VID, CanSignalRangeCheckerInt64_type_invalid,
              paramTypeToString(setRequest.mType));
    }
    else {
        int64_t value = 0;
        if (!mDataPacker.unpack(setRequest.mValue, value)) {
            MLOGW(LogFuncId::VID, CanSignalRangeCheckerInt64_data_invalid_size,
                  setRequest.mValue.size(), setRequest.mKey.c_str());
        }
        else {
            const auto minValue = static_cast<int64_t>(config.mMinValidValue);
            const auto maxValue = static_cast<int64_t>(config.mMaxValidValue);
            if (value < minValue || value > maxValue) {
                MLOGW(LogFuncId::VID, CanSignalRangeCheckerInt64_invalid_value, value, minValue,
                      maxValue, setRequest.mKey.c_str());
            }
            else {
                result = true;
            }
        }
    }
    return result;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
