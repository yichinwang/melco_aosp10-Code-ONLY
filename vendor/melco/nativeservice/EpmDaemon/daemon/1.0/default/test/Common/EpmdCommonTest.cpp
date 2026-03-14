/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdCommon.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

TEST(EpmdCommonTest, ToStringReceiveTrue)
{
    std::string result = toString(true);

    EXPECT_EQ(result, "true");
}

TEST(EpmdCommonTest, ToStringReceiveFalse)
{
    std::string result = toString(false);

    EXPECT_EQ(result, "false");
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com