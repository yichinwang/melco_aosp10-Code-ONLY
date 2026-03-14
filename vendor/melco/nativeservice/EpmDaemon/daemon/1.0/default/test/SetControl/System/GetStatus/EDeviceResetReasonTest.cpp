/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EDeviceResetReason.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Test;

class EDeviceResetReasonTest : public Test {
public:
    EDeviceResetReasonTest() {}
};

TEST_F(EDeviceResetReasonTest, toString)
{
    std::vector<EDeviceResetReason> testInput = {
        EDeviceResetReason::POWER_UP, EDeviceResetReason::RESERVED, EDeviceResetReason::WATCHDOG,
        EDeviceResetReason::SOFTWARE, EDeviceResetReason::USER,     EDeviceResetReason::HARD_FAULT};
    std::vector<std::string> expectedStr = {"POWER_UP", "RESERVED", "WATCHDOG",
                                            "SOFTWARE", "USER",     "HARD_FAULT"};

    for (size_t i = 0; i < testInput.size(); i++) {
        EXPECT_EQ(toString(testInput[i]), expectedStr[i]);
    }

    EDeviceResetReason invalid = (EDeviceResetReason)1000;
    EXPECT_EQ(toString(invalid), "UNKNOWN");
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
