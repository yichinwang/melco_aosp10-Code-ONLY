/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicConfigDefaults.h"

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

auto CyclicConfigDefaults::getCyclicPeriod() -> int
{
    static const int defaultCyclicPeriod{100};
    return defaultCyclicPeriod;
}

auto CyclicConfigDefaults::getLogEnabled() -> bool
{
    static bool defaultLogEnabled{false};
    return defaultLogEnabled;
}

auto CyclicConfigDefaults::getCyclicDataSize() -> int
{
    static int defaultCyclicDataSize{INT32_MIN};
    return defaultCyclicDataSize;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
