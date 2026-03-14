/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"

#include "Formater.h"
#include "libVehicleInfoLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

void MessageReceiver::registerReceiver(common::MessageType messageType,
                                       std::shared_ptr<IRawMessageReceiver> receiver)
{
    MLOGI(LogFuncId::VIL, LogId::MessageReceiver_registerReceiver, static_cast<int>(messageType),
          receiver.get());
    if (!mReceiversTable.count(messageType)) {
        if (!receiver) {
            MLOGW(LogFuncId::VIL, LogId::MessageReceiver_registerReceiver_invalidReceiver_null);
        }
        else {
            mReceiversTable[messageType] = receiver;
        }
    }
    else {
        MLOGW(LogFuncId::VIL,
              LogId::MessageReceiver_registerReceiver_invalidRegistration_alreadyExist);
    }
}

void MessageReceiver::onReadyRead(common::MessageType messageType, const std::vector<uint8_t>& data)
{
    MLOGI(LogFuncId::VIL, LogId::MessageReceiver_onReadyRead, static_cast<int>(messageType),
          common::formatCollection(data).c_str());
    if (mReceiversTable.count(messageType)) {
        mReceiversTable[messageType]->onReceive(messageType, data);
    }
    else {
        MLOGW(LogFuncId::VIL, LogId::MessageReceiver_onReadyRead_receiverIsAbsent);
    }
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
