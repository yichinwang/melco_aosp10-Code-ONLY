/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetAvnuCountersResponseReceiver.h"
#include "AvnuCounters.h"
#include "ECounterGroup.h"
#include "IAvnuCountersResponseListener.h"

#include "Defs.h"
#include "Tbon.h"

#include "EpmdLog.h"

#include <byteswap.h>
#include <string.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

GetAvnuCountersResponseReceiver::GetAvnuCountersResponseReceiver(
    IAvnuCountersResponseListener& listener)
    : mAvnuCountersResponseListener{listener}
{
}

void GetAvnuCountersResponseReceiver::onTimeout(AecpHeader)
{
    mAvnuCountersResponseListener.onTimeout();
}

void GetAvnuCountersResponseReceiver::onReceive(uint8_t status,
                                                AecpHeader aecpHeader,
                                                const std::vector<uint8_t>& data)
{
    const auto descriptorType = aecpHeader.descriptorType;
    const ECounterGroup group = getCounterGroup(descriptorType);

    MLOGI(LogId::GetCountersReceiver_onReceive, descriptorType);

    if (data.size() < AVNU_COUNTERS_INPUT_VECTOR_SIZE * 4 || group == ECounterGroup::UNKNOWN) {
        MLOGW(LogId::GetCountersReceiver_onReceive_err, descriptorType);
        mAvnuCountersResponseListener.onError(group);
    }
    else if (status != AVDECC_RESPONSE_STATUS_SUCCESS) {
        MLOGW(LogId::GetCountersReceiver_onReceive_not_success_status, status);
        mAvnuCountersResponseListener.onError(group);
    }
    else {
        std::vector<uint32_t> objectBytes;
        objectBytes.resize(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0);
        memcpy(objectBytes.data(), data.data(), AVNU_COUNTERS_INPUT_VECTOR_SIZE * 4);
        for (auto it = std::begin(objectBytes) + 1; it != std::end(objectBytes); ++it) {
            // Change endian order for each received counter
            *it = bswap_32(*it);  // LCOV_EXCL_BR_LINE
        }                         // LCOV_EXCL_LINE
        mAvnuCountersResponseListener.onReceive(group, AvnuCounters{objectBytes});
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
