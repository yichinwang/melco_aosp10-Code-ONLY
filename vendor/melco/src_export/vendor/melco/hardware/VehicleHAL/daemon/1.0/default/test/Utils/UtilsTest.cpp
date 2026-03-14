/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Utils.h"

#include <gtest/gtest.h>

#include <cstdint>
#include <string>
#include <vector>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

TEST(UtilsTest, toString)
{
    const std::string expectedResult{"1 ff 2 fe "};
    const std::vector<uint8_t> inData{0x01, 0xff, 0x02, 0xfe};

    EXPECT_EQ(toString(inData), expectedResult);
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor