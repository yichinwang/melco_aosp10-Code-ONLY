/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeRequestMsgResponseProcessor.h"
#include "IReceivedMsgsAwaitingSending.h"
#include "ISelfRebootRequester.h"
#include "ISentMsgsAwaitingResponse.h"
#include "ISequenceNumberGenerator.h"
#include "ISignalChangeResponseListener.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ChangeRequestMsgResponseProcessor::ChangeRequestMsgResponseProcessor(
    ISentMsgsAwaitingResponse& resp,
    IReceivedMsgsAwaitingSending& msg,
    ISequenceNumberGenerator& seq,
    ISelfRebootRequester& reboot)
    : mSentMsgsAwaitingResponse{resp}
    , mReceivedMsgsAwaitingSending{msg}
    , mSequenceNumberGenerator{seq}
    , mSelfRebootRequester{reboot}
{
}

auto ChangeRequestMsgResponseProcessor::onReceiveResponse(
    const uint8_t seqNumber,
    const SignalChangeResponseStatus responseStatus,
    const std::vector<int>& signalIDs) -> void
{
    auto changeRequestMessage = getMessage(SequenceNumber{seqNumber});
    if (changeRequestMessage != nullptr) {
        if (responseStatus == SignalChangeResponseStatus::SUCCESS) {
            handleSuccess(std::move(changeRequestMessage));
        }
        else {
            MLOGW(LogFuncId::VID,
                  ChangeRequestMsgResponseProcessor_onReceiveResponse_resp_status_FAILURE_msg_sn,
                  static_cast<int32_t>(seqNumber));
            handleFailure(std::move(changeRequestMessage), signalIDs);
        }
    }
    else {
        MLOGW(LogFuncId::VID,
              ChangeRequestMsgResponseProcessor_onReceiveResponse_Cant_get_msg_by_sequence_number,
              static_cast<int32_t>(seqNumber));
    }
}

auto ChangeRequestMsgResponseProcessor::getMessage(const SequenceNumber& seqNumber)
    -> std::unique_ptr<ChangeRequestMsg>
{
    return mSentMsgsAwaitingResponse.extractChangeRequestMsg(seqNumber);
}

auto ChangeRequestMsgResponseProcessor::handleFailure(std::unique_ptr<ChangeRequestMsg> msg,
                                                      const std::vector<int>& signalIDs) -> void
{
    if (msg->getSentRequestsCounter() >= mMaxSendingAttempts) {
        dropMsg(std::move(msg));
    }
    else {
        updateMsg(std::move(msg), signalIDs);
    }
}

auto ChangeRequestMsgResponseProcessor::handleSuccess(std::unique_ptr<ChangeRequestMsg> msg) -> void
{
    mSequenceNumberGenerator.releaseNumber(msg->getSequenceNumber());
}

auto ChangeRequestMsgResponseProcessor::dropMsg(std::unique_ptr<ChangeRequestMsg> msg) -> void
{
    mSequenceNumberGenerator.releaseNumber(msg->getSequenceNumber());
    MLOGW(
        LogFuncId::VID,
        LogId::
            ChangeRequestMsgResponseProcessor_onReceiveResponse_failed_more_than_requesting_reboot,
        static_cast<int32_t>(mMaxSendingAttempts),
        static_cast<int32_t>(msg->getSequenceNumber().getValue()));
    mSelfRebootRequester.requestSelfReboot();
}

auto ChangeRequestMsgResponseProcessor::updateMsg(std::unique_ptr<ChangeRequestMsg> msg,
                                                  const std::vector<int>& signalIDs) -> void
{
    std::vector<ChangeRequestData> data;
    for (const auto& signal : signalIDs) {
        if (msg->isChangeRequestPresentBySignalId(signal)) {
            data.push_back(msg->getChangeRequestBySignalId(signal));
        }
    }
    auto newMsg{std::make_unique<ChangeRequestMsg>(msg->getSequenceNumber(), std::move(data),
                                                   msg->getSentRequestsCounter())};
    newMsg->setResponseTimepoint(std::chrono::steady_clock::now());
    mReceivedMsgsAwaitingSending.addChangeRequestMsg(std::move(newMsg));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
