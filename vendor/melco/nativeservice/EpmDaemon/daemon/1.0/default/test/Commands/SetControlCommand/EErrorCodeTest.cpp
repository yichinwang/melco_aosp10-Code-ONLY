/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EErrorCode.h"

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

TEST(EErrorCodeTest, toStringValidTest)
{
    std::vector<std::string> strings = {"PARSE_ERROR", "INVALID_REQUEST", "METHOD_NOT_FOUND"};

    std::vector<EErrorCode> enums = {EErrorCode::PARSE_ERROR, EErrorCode::INVALID_REQUEST,
                                     EErrorCode::METHOD_NOT_FOUND};

    for (size_t i = 0; i < strings.size(); i++) {
        ASSERT_EQ(strings[i], toString(enums[i]));
    }
}

TEST(EErrorCodeTest, toStringUnknownParamTest)
{
    std::string expected = "UNKNOWN";
    uint8_t param = 228;
    ASSERT_EQ(expected, toString((EErrorCode)param));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
