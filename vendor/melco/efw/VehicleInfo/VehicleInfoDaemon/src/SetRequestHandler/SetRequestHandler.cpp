/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRequestHandler.h"
#include "ICanChangeProcessor.h"
#include "ISetResponseSender.h"

#include <SetResponse.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SetRequestHandler::SetRequestHandler(ICanChangeProcessor& canChangeProcessor,
                                     ISetResponseSender& setResponseSender)
    : mICanChangeProcessor{canChangeProcessor}
    , mISetResponseSender{setResponseSender}
{
}

void SetRequestHandler::handleSet(int clientId, const common::SetRequest& setRequest)
{
    auto responseStatus{mICanChangeProcessor.process(clientId, setRequest)};
    int requestId{setRequest.mRequestId};
    common::SetResponse setResponse{requestId, responseStatus, common::ParamType::TYPE_RAW};
    mISetResponseSender.sendResponse(clientId, setResponse);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
