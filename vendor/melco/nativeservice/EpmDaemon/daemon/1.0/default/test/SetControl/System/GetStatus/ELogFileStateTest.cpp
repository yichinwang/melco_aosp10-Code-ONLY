/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ELogFileState.h"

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

class ELogFileStateTest : public Test {
public:
    ELogFileStateTest() {}
};

TEST_F(ELogFileStateTest, eLogFileStateToString)
{
    std::vector<ELogFileState> testInput = {ELogFileState::UNAVAILABLE, ELogFileState::READY,
                                            ELogFileState::OVERFLOW};
    std::vector<std::string> expectedStr = {"UNAVAILABLE", "READY", "OVERFLOW"};

    for (size_t i = 0; i < testInput.size(); i++) {
        EXPECT_EQ(toString(testInput[i]), expectedStr[i]);
    }

    ELogFileState invalid = (ELogFileState)1000;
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
