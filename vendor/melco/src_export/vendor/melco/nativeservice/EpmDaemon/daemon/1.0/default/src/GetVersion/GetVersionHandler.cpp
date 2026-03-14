/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetVersionHandler.h"
#include "EpmdLog.h"
#include "IReadMetaInfoSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

GetVersionHandler::GetVersionHandler(
    IReadMetaInfoSender& readMetaInfoSender,
    std::shared_ptr<IReadMetaInfoResponseListener> readMetaInfoResponseListener)
    : mReadMetaInfoSender{readMetaInfoSender}
    , mReadMetaInfoResponseListener{readMetaInfoResponseListener}
{
}

void GetVersionHandler::requestVersion()
{
    if (mReadMetaInfoResponseListener != nullptr) {
        mReadMetaInfoSender.requestMetaInfo(mReadMetaInfoResponseListener);
    }
    else {
        MLOGW(LogId::GetVersionHandler_requestVersion_responseListener_is_null);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
