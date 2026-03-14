/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EGetStateError.h"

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

TEST(EGetStateErrorTest, toStringKnown)
{
    std::vector<std::string> expected = {"NOT_FOUND", "NOT_AVAILABLE", "COMMON_ERROR"};
    std::vector<EGetStateError> input = {EGetStateError::NOT_FOUND, EGetStateError::NOT_AVAILABLE,
                                         EGetStateError::COMMON_ERROR};

    for (size_t i = 0; i < expected.size(); i++) {
        EXPECT_EQ(expected[i], toString(input[i]));
    }
}

TEST(EGetStateErrorTest, toStringUnknown)
{
    std::string expected = "UNKNOWN";
    uint8_t input = 123;

    EXPECT_EQ(expected, toString((EGetStateError)input));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
