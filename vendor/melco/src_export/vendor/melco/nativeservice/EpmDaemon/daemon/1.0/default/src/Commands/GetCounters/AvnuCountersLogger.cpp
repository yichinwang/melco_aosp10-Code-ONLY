/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvnuCountersLogger.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it only uses log
// system calls which cannot be mocked

#include "AvnuCounters.h"
#include "ECounterGroup.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void AvnuCountersLogger::logCounters(ECounterGroup group,
                                     const AvnuCounters& counters,
                                     const std::vector<uint8_t>& indexes,
                                     uint32_t differentCounters)
{
    switch (group) {
    case ECounterGroup::AVB_INTERFACE: {
        const uint32_t counter0 = counters.value(indexes.at(0));
        const uint32_t counter1 = counters.value(indexes.at(1));
        const uint32_t counter2 = counters.value(indexes.at(2));
        MLOGI(LogId::AvnuCountersLogger_logCounters_Avb_Interface, differentCounters, counter0,
              counter1, counter2);
        break;
    }
    case ECounterGroup::CLOCK_DOMAIN: {
        const uint32_t counter0 = counters.value(indexes.at(0));
        const uint32_t counter1 = counters.value(indexes.at(1));
        MLOGI(LogId::AvnuCountersLogger_logCounters_Clock_Domain, differentCounters, counter0,
              counter1);
        break;
    }
    case ECounterGroup::STREAM_INPUT: {
        const uint32_t counter0 = counters.value(indexes.at(0));
        const uint32_t counter1 = counters.value(indexes.at(1));
        const uint32_t counter2 = counters.value(indexes.at(2));
        const uint32_t counter3 = counters.value(indexes.at(3));
        const uint32_t counter4 = counters.value(indexes.at(4));
        const uint32_t counter5 = counters.value(indexes.at(5));
        const uint32_t counter6 = counters.value(indexes.at(6));
        const uint32_t counter7 = counters.value(indexes.at(7));
        const uint32_t counter8 = counters.value(indexes.at(8));
        const uint32_t counter9 = counters.value(indexes.at(9));
        const uint32_t counter10 = counters.value(indexes.at(10));
        MLOGI(LogId::AvnuCountersLogger_logCounters_Stream_Input, differentCounters, counter0,
              counter1, counter2, counter3, counter4, counter5, counter6, counter7, counter8,
              counter9, counter10);
        break;
    }
    default:
        break;
    };
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
