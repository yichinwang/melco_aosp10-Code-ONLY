/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it contains only
// logging, and has no logic.

#include "SystemLogLogger.h"
#include "SystemLogEntry.h"

#include "EpmdLog.h"

#include <iomanip>
#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

std::string dataToString(const std::vector<uint32_t>& buffer)
{
    std::stringstream ss;
    ss << std::hex;
    for (auto it = std::begin(buffer); it != std::cend(buffer); it++) {
        ss << *it << ",";
    }

    const auto str = ss.str();

    // remove last comma
    return str.substr(0, str.length() - 1);
}

void SystemLogLogger::logEntries(const std::vector<SystemLogEntry>& logEntries)
{
    for (const auto& systemLogEntry : logEntries) {
        MLOGI(LogId::SystemLogLogger_logEntries, systemLogEntry.type, systemLogEntry.timestamp,
              systemLogEntry.uniqueIdentifier, dataToString(systemLogEntry.data).c_str());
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
