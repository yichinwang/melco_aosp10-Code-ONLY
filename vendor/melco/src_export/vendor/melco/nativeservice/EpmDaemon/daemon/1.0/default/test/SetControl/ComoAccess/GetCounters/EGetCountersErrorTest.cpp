/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EGetCountersError.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <string>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

TEST(EGetCountersErrorTest, toStringKnown)
{
    std::vector<std::string> expected = {"NOT_FOUND", "NOT_SUPPORTED", "COMMON_ERROR"};
    std::vector<EGetCountersError> input = {EGetCountersError::NOT_FOUND,
                                            EGetCountersError::NOT_SUPPORTED,
                                            EGetCountersError::COMMON_ERROR};

    for (size_t i = 0; i < expected.size(); i++) {
        EXPECT_EQ(expected[i], toString(input[i]));
    }
}

TEST(EGetCountersErrorTest, toStringUnknown)
{
    std::string expected = "UNKNOWN";
    uint8_t input = 123;

    EXPECT_EQ(expected, toString((EGetCountersError)input));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
