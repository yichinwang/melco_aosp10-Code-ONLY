/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeNotificatorRaw.h"
#include "libVehicleInfoLog.h"

#include <Formater.h>
#include <SignalNameConverter.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

ChangeNotificatorRaw::ChangeNotificatorRaw()
    : mIsListenerSet{false}
{
}

void ChangeNotificatorRaw::setListener(
    std::weak_ptr<com::mitsubishielectric::ahu::vehicleinfo::IVehicleInfoListener> listener)
{
    mVehicleInfoListener = listener;
    mIsListenerSet = true;
}

void ChangeNotificatorRaw::notifyChange(const std::string& name, const std::vector<uint8_t>& value)
{
    std::shared_ptr<IVehicleInfoListener> listener = mVehicleInfoListener.lock();
    if (!listener) {
        if (mIsListenerSet) {
            mIsListenerSet = false;
            MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorRaw_invalidListener);
        }
    }
    else {
        common::SignalNameConverter::SignalName signalName;
        const auto validName{common::SignalNameConverter::disassembleFullName(name, signalName)};
        if (validName) {
            // this log is really necessary for debugging
            std::string valueStr{common::formatCollection(value, true)};
            std::string paramNameValue{name + ":" + valueStr};
            MLOGI(LogFuncId::VIL, LogId::ChangeNotificatorRaw_notifyChange_notify_change,
                  paramNameValue);

            listener.get()->notifyChange(signalName.channelName, signalName.frameName,
                                         signalName.signalName, value);
        }
        else {
            MLOGW(LogFuncId::VIL, LogId::ChangeNotificatorRaw_notifyChange_invalid_name, name);
        }
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
