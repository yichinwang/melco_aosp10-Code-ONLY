/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeNotificatorInt.h"
#include "libVehicleInfoLog.h"

#include <DataPacker.h>
#include <SignalNameConverter.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

ChangeNotificatorInt::ChangeNotificatorInt(IDataPacker& dataPacker)
    : mDataPacker{dataPacker}
    , mIsListenerSet{false}
{
}

void ChangeNotificatorInt::setListener(
    std::weak_ptr<com::mitsubishielectric::ahu::vehicleinfo::IVehicleInfoListener> listener)
{
    mVehicleInfoListener = listener;
    mIsListenerSet = true;
}

void ChangeNotificatorInt::notifyChange(const std::string& name, const std::vector<uint8_t>& value)
{
    std::shared_ptr<IVehicleInfoListener> listener = mVehicleInfoListener.lock();
    if (!listener) {
        if (mIsListenerSet) {
            mIsListenerSet = false;
            MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorInt_invalidListener);
        }
    }
    else {
        int intValue;
        if (mDataPacker.unpack(value, intValue)) {
            common::SignalNameConverter::SignalName signalName;
            const auto validName{
                common::SignalNameConverter::disassembleFullName(name, signalName)};
            if (validName) {
                // this log is really necessary for debugging
                std::string valueStr{std::to_string(intValue)};
                std::string paramNameValue{name + ":" + valueStr};
                MLOGI(LogFuncId::VIL, LogId::ChangeNotificatorInt_notifyChange_notify_change,
                      paramNameValue);

                listener.get()->notifyChange(signalName.channelName, signalName.frameName,
                                             signalName.signalName, intValue);
            }
            else {
                MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorInt_notifyChange_invalid_name, name);
            }
        }
        else {
            MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorInt_notifyChange_dataConversionFailed);
        }
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
