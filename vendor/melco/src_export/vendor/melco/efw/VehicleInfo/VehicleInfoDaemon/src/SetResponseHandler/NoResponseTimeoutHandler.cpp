/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NoResponseTimeoutHandler.h"
#include "ISentMsgsAwaitingResponse.h"
#include "ISequenceNumberGenerator.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

NoResponseTimeoutHandler::NoResponseTimeoutHandler(
    ISentMsgsAwaitingResponse& sentMsgsAwaitingResponse,
    ISequenceNumberGenerator& sequenceNumberGenerator)
    : mSentMsgsAwaitingResponse{sentMsgsAwaitingResponse}
    , mSequenceNumberGenerator{sequenceNumberGenerator}
{
}

auto NoResponseTimeoutHandler::operator()() -> void
{
    auto expired = mSentMsgsAwaitingResponse.extractExpired();

    for (const auto& msg : expired) {
        auto seqNumber = msg->getSequenceNumber();
        MLOGW(
            LogFuncId::VID,
            LogId::
                NoResponseTimeoutHandler_operator_call_No_response_for_set_request_msg_sequence_number,
            static_cast<int32_t>(seqNumber.getValue()));
        mSequenceNumberGenerator.releaseNumber(seqNumber);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
