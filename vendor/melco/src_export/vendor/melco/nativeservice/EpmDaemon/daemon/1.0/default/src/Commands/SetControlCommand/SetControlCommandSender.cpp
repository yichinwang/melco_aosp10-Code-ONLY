/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetControlCommandSender.h"

#include "AecpHeader.h"
#include "IAecpSender.h"
#include "IAecpSequenceIdGenerator.h"

#include "Tbon.h"

#include "EpmdLog.h"

constexpr uint16_t CONTROL_FLAG_COMMAND = 0x0018;
constexpr uint16_t CONTROL_DESCRIPTOR = 0x001a;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

SetControlCommandSender::SetControlCommandSender(IAecpSender& sender,
                                                 IAecpSequenceIdGenerator& seqIdGen)
    : mAecpSender{sender}
    , mSequenceIdGen{seqIdGen}
{
}

bool SetControlCommandSender::send(uint16_t descriptorIndex,
                                   const std::vector<TbonParameter>& params,
                                   const std::chrono::milliseconds timeout,
                                   bool logResponse)
{
    return send(mSequenceIdGen.nextId(), descriptorIndex, params, timeout, logResponse);
}

bool SetControlCommandSender::send(uint16_t sequenceId,
                                   const std::chrono::milliseconds timeout,
                                   bool logResponse)
{
    std::lock_guard<std::mutex> lock{mRequestsMutex};
    bool result = false;
    if (mRequests.count(sequenceId)) {
        Request& request = mRequests[sequenceId];
        result = send(sequenceId, request.descriptorIndex, request.params, timeout, logResponse);
        mRequests.erase(sequenceId);
    }
    else {
        MLOGW(LogId::SetControlCommanSender_send_invalid_sequence_id, sequenceId);
    }
    return result;
}

uint16_t SetControlCommandSender::prepare(uint16_t descriptorIndex,
                                          const std::vector<TbonParameter>& params)
{
    const uint16_t aecpSequenceId = mSequenceIdGen.nextId();
    std::lock_guard<std::mutex> lock{mRequestsMutex};
    // LCOV_EXCL_START
    if (mRequests.count(aecpSequenceId)) {
        MLOGW(LogId::SetControlCommanSender_prepare_reuse_sequence_id, aecpSequenceId);
    }
    // LCOV_EXCL_STOP
    else {
        mRequests[aecpSequenceId] = {descriptorIndex, params};
    }
    return aecpSequenceId;
}

bool SetControlCommandSender::send(uint16_t aecpSequenceId,
                                   uint16_t descriptorIndex,
                                   const std::vector<TbonParameter>& params,
                                   const std::chrono::milliseconds timeout,
                                   bool logResponse)
{
    const AecpHeader AECP_CONTROL_HEADER = {
        .sequenceId = aecpSequenceId,
        .flagCommand = CONTROL_FLAG_COMMAND,
        .descriptorType = CONTROL_DESCRIPTOR,
        .descriptorIndex = descriptorIndex,
    };

    // Use AECP sequnceId value as TLV sequenceId
    std::vector<TbonParameter> paramsWithSequence{std::move(params)};
    paramsWithSequence.emplace_back(TbonParamType::UINT16,
                                    tbon_fromUint16(AECP_CONTROL_HEADER.sequenceId));

    const auto bytes = toByteArray(paramsWithSequence);
    const auto rootObjectBytes = toRootObject(bytes);

    return mAecpSender.send(AECP_CONTROL_HEADER, rootObjectBytes, timeout, logResponse);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
