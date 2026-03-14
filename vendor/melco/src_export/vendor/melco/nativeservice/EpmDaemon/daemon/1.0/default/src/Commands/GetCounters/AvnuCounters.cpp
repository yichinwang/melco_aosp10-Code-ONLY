/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvnuCounters.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

AvnuCounters::AvnuCounters(const std::vector<uint32_t>& counters)
{
    mCounters.assign(counters.begin() + 1, counters.end());
}

uint32_t AvnuCounters::value(uint8_t position) const
{
    if (position >= mCounters.size()) {
        MLOGW(LogId::AvnuCounters_value_out_of_range);
        return AVNU_COUNTER_DEFAULT_VALUE;
    }
    return mCounters[position];
}

bool AvnuCounters::setValue(uint8_t position, uint32_t value)
{
    if (position >= mCounters.size()) {
        MLOGW(LogId::AvnuCounters_setValue_out_of_range);
        return false;
    }
    else {
        mCounters[position] = value;
        return true;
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
