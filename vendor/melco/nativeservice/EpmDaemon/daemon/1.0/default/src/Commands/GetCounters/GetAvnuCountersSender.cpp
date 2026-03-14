/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetAvnuCountersSender.h"
#include "AecpHeader.h"
#include "EpmdLog.h"
#include "IAecpSender.h"
#include "IAecpSequenceIdGenerator.h"
#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

constexpr uint16_t GET_COUNTERS_COMMAND = 0x0029;
constexpr uint16_t COUNTERS_DESCRIPTOR_INDEX = 0x0000;

GetAvnuCountersSender::GetAvnuCountersSender(IAecpSender& aecpSender,
                                             IAecpSequenceIdGenerator& generator)
    : mAecpSender{aecpSender}
    , mAecpSequenceIdGenerator{generator}
{
}

void GetAvnuCountersSender::sendGetCountersRequest(ECounterGroup counterGroup)
{
    const AecpHeader COUNTERS_HEADER = {
        .flagCommand = GET_COUNTERS_COMMAND,
        .descriptorType = static_cast<uint16_t>(counterGroup),
        .descriptorIndex = COUNTERS_DESCRIPTOR_INDEX,
        .sequenceId = mAecpSequenceIdGenerator.nextId(),
    };

    MLOGI(LogId::GetCountersSender_sendGetCountersRequest, COUNTERS_HEADER.descriptorType);

    mAecpSender.send(COUNTERS_HEADER, {}, DEFAULT_AVDECC_TIMEOUT);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
