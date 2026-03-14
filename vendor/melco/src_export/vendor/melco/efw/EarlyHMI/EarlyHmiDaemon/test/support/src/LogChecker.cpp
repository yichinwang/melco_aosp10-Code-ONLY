/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

static TestLogChecker logCheckerInstance;

TestLogChecker& getLogChecker() { return logCheckerInstance; }

bool TestLogChecker::check(uint32_t logId)
{
    std::string requiredSubstring = "Log:" + std::to_string(logId) + "\n";

    if (m_log.find(requiredSubstring) == std::string::npos) {
        return false;
    }
    else {
        return true;
    }
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com