/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ERebootError.h"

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

class ERebootErrorTest : public Test {
public:
    ERebootErrorTest() {}
};

TEST_F(ERebootErrorTest, toStringValid)
{
    std::vector<ERebootError> testInput = {ERebootError::NOT_AVAILABLE, ERebootError::COMMON_ERROR};
    std::vector<std::string> expectedStr = {"NOT_AVAILABLE", "COMMON_ERROR"};

    for (size_t i = 0; i < testInput.size(); i++) {
        EXPECT_EQ(toString(testInput[i]), expectedStr[i]);
    }
}

TEST_F(ERebootErrorTest, ToStringInValid)
{
    ERebootError invalid = (ERebootError)123;
    std::string expected = "UNKNOWN_ERROR";
    EXPECT_EQ(expected, toString(invalid));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
