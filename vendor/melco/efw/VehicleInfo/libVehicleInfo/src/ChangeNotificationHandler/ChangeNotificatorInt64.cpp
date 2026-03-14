/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeNotificatorInt64.h"
#include "libVehicleInfoLog.h"

#include <SignalNameConverter.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

ChangeNotificatorInt64::ChangeNotificatorInt64(IDataPacker& dataPacker)
    : mDataPacker{dataPacker}
    , mIsListenerSet{false}
{
}

void ChangeNotificatorInt64::setListener(
    std::weak_ptr<com::mitsubishielectric::ahu::vehicleinfo::IVehicleInfoListener> listener)
{
    mVehicleInfoListener = listener;
    mIsListenerSet = true;
}

void ChangeNotificatorInt64::notifyChange(const std::string& name,
                                          const std::vector<uint8_t>& value)
{
    std::shared_ptr<IVehicleInfoListener> listener = mVehicleInfoListener.lock();
    if (!listener) {
        if (mIsListenerSet) {
            mIsListenerSet = false;
            MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorInt64_invalidListener);
        }
    }
    else {
        int64_t intValue;
        if (mDataPacker.unpack(value, intValue)) {
            common::SignalNameConverter::SignalName signalName;
            const auto validName{
                common::SignalNameConverter::disassembleFullName(name, signalName)};
            if (validName) {
                // this log is really necessary for debugging
                std::string valueStr{std::to_string(intValue)};
                std::string paramNameValue{name + ":" + valueStr};
                MLOGI(LogFuncId::VIL, LogId::ChangeNotificatorInt64_notifyChange_notify_change,
                      paramNameValue);

                listener->notifyChange(signalName.channelName, signalName.frameName,
                                       signalName.signalName, intValue);
            }
            else {
                MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorInt64_notifyChange_invalid_name,
                      name);
            }
        }
        else {
            MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorInt64_notifyChange_dataConversionFailed);
        }
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
