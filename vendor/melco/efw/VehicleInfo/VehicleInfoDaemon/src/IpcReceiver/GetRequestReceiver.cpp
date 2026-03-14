/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetRequestReceiver.h"
#include "GetRequest.h"

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace common;

GetRequestReceiver::GetRequestReceiver(IGetRequestHandler& getRequestHandler)
    : mGetRequestHandler{getRequestHandler}
{
}

void GetRequestReceiver::onReceive(int clientId,
                                   MessageType type,
                                   const std::vector<uint8_t>& rawRequest)
{
    if (type == MessageType::GET_REQUEST) {
        GetRequest getRequest;
        deserialize(rawRequest, getRequest);
        mGetRequestHandler.handleGet(clientId, getRequest);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::GetRequestReceiver_onReceive_Wrong_message_type,
              static_cast<uint8_t>(type));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
