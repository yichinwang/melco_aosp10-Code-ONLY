/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartStopCommandSender.h"

#include "AecpHeader.h"
#include "Defs.h"
#include "IAecpSender.h"
#include "IAecpSequenceIdGenerator.h"
#include "IResultNotifier.h"
#include "StartStopCommon.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

StartStopCommandSender::StartStopCommandSender(IAecpSender& aecpSender,
                                               IAecpSequenceIdGenerator& seqIdGen,
                                               IResultNotifier& resultNotifier)
    : mAecpSender{aecpSender}
    , mSequenceIdGen{seqIdGen}
    , mResultNotifier{resultNotifier}
{
}

void StartStopCommandSender::sendStart()
{
    const AecpHeader AECP_START_HEADER = {
        .sequenceId = mSequenceIdGen.nextId(),
        .flagCommand = START_STREAM_FLAG_COMMAND,
        .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
        .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
    };

    MLOGI(LogId::StartStopCommandSender_sendingStart);
    const auto result = mAecpSender.send(AECP_START_HEADER, {}, DEFAULT_AVDECC_TIMEOUT,
                                         RESPONSE_AVDECC_TIMEOUT, true);
    if (!result) {
        mResultNotifier.onStartAudioStreamResult(
            EStartStopStreamResult::START_STOP_STREAMING_CMD_FAILED);
    }
}

void StartStopCommandSender::sendStop()
{
    const AecpHeader AECP_STOP_HEADER = {
        .sequenceId = mSequenceIdGen.nextId(),
        .flagCommand = STOP_STREAM_FLAG_COMMAND,
        .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
        .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
    };

    MLOGI(LogId::StartStopCommandSender_sendingStop);
    const auto result = mAecpSender.send(AECP_STOP_HEADER, {}, DEFAULT_AVDECC_TIMEOUT,
                                         RESPONSE_AVDECC_TIMEOUT, true);
    if (!result) {
        mResultNotifier.onStopAudioStreamResult(
            EStartStopStreamResult::START_STOP_STREAMING_CMD_FAILED);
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
