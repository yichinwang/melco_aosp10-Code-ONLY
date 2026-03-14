/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerInt.h"
#include "CanSignalConfig.h"
#include "DataPacker.h"
#include "SetRequest.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CanSignalRangeCheckerInt::CanSignalRangeCheckerInt(IDataPacker& dataPacker)
    : mDataPacker{dataPacker}
{
}

bool CanSignalRangeCheckerInt::validate(const common::SetRequest& setRequest,
                                        const CanSignalConfig& config) const
{
    using common::ParamType;
    bool result = false;
    if (ParamType::TYPE_INT != setRequest.mType) {
        MLOGW(LogFuncId::VID, CanSignalRangeCheckerInt_type_invalid,
              paramTypeToString(setRequest.mType));
    }
    else {
        int32_t value = 0;
        if (!mDataPacker.unpack(setRequest.mValue, value)) {
            MLOGW(LogFuncId::VID, CanSignalRangeCheckerInt_data_invalid_size,
                  setRequest.mValue.size(), setRequest.mKey.c_str());
        }
        else {
            auto minValue = static_cast<int32_t>(config.mMinValidValue);
            auto maxValue = static_cast<int32_t>(config.mMaxValidValue);
            if (value < minValue || value > maxValue) {
                MLOGW(LogFuncId::VID, CanSignalRangeCheckerInt_invalid_value, value, minValue,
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
