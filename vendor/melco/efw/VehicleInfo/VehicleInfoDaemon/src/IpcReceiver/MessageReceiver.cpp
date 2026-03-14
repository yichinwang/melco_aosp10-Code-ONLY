/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

void MessageReceiver::onMessageReady(int clientId,
                                     common::MessageType type,
                                     const std::vector<uint8_t>& data)
{
    auto it = mReceivers.find(type);
    if (it != mReceivers.end()) {
        auto& receiver = it->second;
        receiver->onReceive(clientId, type, data);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::MessageReceiver_onMessageReady_No_such_listener,
              static_cast<uint8_t>(type));
    }
}

void MessageReceiver::registerReceiver(common::MessageType type,
                                       std::shared_ptr<IRawMessageReceiver> receiver)
{
    if (receiver) {
        if (!mReceivers.insert(std::make_pair(type, receiver)).second) {
            MLOGW(LogFuncId::VID, LogId::MessageReceiver_registerReceiver_Already_registered,
                  static_cast<uint8_t>(type));
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::MessageReceiver_registerReceiver_Invalid_receiver,
              static_cast<uint8_t>(type));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
