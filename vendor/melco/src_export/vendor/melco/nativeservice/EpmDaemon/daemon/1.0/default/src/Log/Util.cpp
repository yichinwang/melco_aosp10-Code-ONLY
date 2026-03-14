/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Util.h"

#include <iomanip>
#include <sstream>

#include "EpmdLog.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this unit uses functions
// and methods that cannot be mocked and tested.

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

constexpr size_t STR_MAX = 120;

void outputBuffer(std::vector<uint8_t>::const_iterator itBegin,
                  std::vector<uint8_t>::const_iterator itEnd,
                  LogId logId)
{
    std::stringstream ss;
    ss << std::hex << std::setfill('0');

    for (auto it = itBegin; it != itEnd; ++it) {
        ss << "0x" << std::setw(2) << static_cast<int>(*it) << " ";
        // 5 is reserved for the next characters in a case of continuation adding
        if (ss.str().size() >= (STR_MAX - 5)) {
            MLOGI(logId, ss.str().c_str());
            // Clear stream
            ss.str("");
        }
    }
    // If there are any bytes left - log them
    if (!ss.str().empty()) {
        MLOGI(logId, ss.str().c_str());
        ss.str("");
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

// LCOV_EXCL_STOP
