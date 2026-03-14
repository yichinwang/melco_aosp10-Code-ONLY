/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SentMsgsAwaitingResponseFiller.h"

#include "ChangeRequestMsg.h"
#include "ISentMsgsAwaitingResponse.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SentMsgsAwaitingResponseFiller::SentMsgsAwaitingResponseFiller(
    ISentMsgsAwaitingResponse& SentMsgAwaitingResponse)
    : mSentMsgsAwaitingResponse{SentMsgAwaitingResponse}
{
}

void SentMsgsAwaitingResponseFiller::onMsgSend(std::unique_ptr<ChangeRequestMsg> changeRequestMsg)
{
    if (changeRequestMsg != nullptr) {
        mSentMsgsAwaitingResponse.addChangeRequestMsg(std::move(changeRequestMsg));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
