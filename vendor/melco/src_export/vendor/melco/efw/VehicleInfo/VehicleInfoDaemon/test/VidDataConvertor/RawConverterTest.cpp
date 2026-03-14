/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawConverter.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TEST(RawConverterTest, testConversion)
{
    const RawConverter converter;
    const std::vector<uint8_t> src{1, 2, 3, 4};
    std::vector<uint8_t> dst;

    converter.convert("", src, dst);
    ASSERT_EQ(src, dst);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
