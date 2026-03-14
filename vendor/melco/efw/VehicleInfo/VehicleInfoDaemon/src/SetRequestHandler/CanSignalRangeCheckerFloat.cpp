/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeCheckerFloat.h"

#include "DataPacker.h"
#include "Formater.h"

#include "CanSignalConfig.h"
#include "SetRequest.h"

#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CanSignalRangeCheckerFloat::CanSignalRangeCheckerFloat(IDataPacker& dataPacker)
    : mDataPacker{dataPacker}
{
}

bool CanSignalRangeCheckerFloat::validate(const common::SetRequest& setRequest,
                                          const CanSignalConfig& config) const
{
    bool result = false;

    if (setRequest.mType == common::ParamType::TYPE_FLOAT) {
        float valueToSet = 0;

        if (mDataPacker.unpack(setRequest.mValue, valueToSet)) {
            const auto signalMin = config.mMinValidValue;
            const auto signalMax = config.mMaxValidValue;

            if (valueToSet >= signalMin && valueToSet <= signalMax) {
                result = true;
            }
            else {
                MLOGW(LogFuncId::VID, LogId::CanSignalRangeCheckerFloat_outOfRange, valueToSet,
                      signalMin, signalMax, setRequest.mKey.c_str());
            }
        }
        else {
            MLOGW(LogFuncId::VID, LogId::CanSignalRangeCheckerFloat_cannotUnpack,
                  (common::formatCollection(setRequest.mValue) + " for key " + setRequest.mKey)
                      .c_str());
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::CanSignalRangeCheckerFloat_wrongType,
              paramTypeToString(setRequest.mType));
    }

    return result;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
