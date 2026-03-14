/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequestReceiver.h"

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

SetRequestReceiver::SetRequestReceiver(ISetRequestHandler& setRequestHandler)
    : mSetRequestHandler{setRequestHandler}
{
}

void SetRequestReceiver::onReceive(int clientId,
                                   common::MessageType type,
                                   const std::vector<uint8_t>& rawRequest)
{
    if (type == MessageType::SET_REQUEST) {
        SetRequest setRequest;
        deserialize(rawRequest, setRequest);
        mSetRequestHandler.handleSet(clientId, setRequest);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::SetRequestReceiver_onReceive_Wrong_message_type,
              static_cast<uint8_t>(type));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
