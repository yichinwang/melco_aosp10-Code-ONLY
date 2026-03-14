/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameParamConfig.h"

#include "gmock/gmock.h"
#include "gtest/gtest.h"

using namespace testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TEST(FrameParamConfigTest, sizeInBytes_0bits)
{
    FrameParamConfig config_0{"TEST_PARAM", 0, 0, 0.0, 0.0, ByteOrder::BigEndian};
    ASSERT_EQ(0UL, config_0.sizeInBytes());
}

TEST(FrameParamConfigTest, sizeInBytes_1bits)
{
    FrameParamConfig config_1{"TEST_PARAM", 1, 0, 0.0, 0.0, ByteOrder::BigEndian};
    ASSERT_EQ(1UL, config_1.sizeInBytes());
}

TEST(FrameParamConfigTest, sizeInBytes_7bits)
{
    FrameParamConfig config_7{"TEST_PARAM", 7, 0, 0.0, 0.0, ByteOrder::BigEndian};
    ASSERT_EQ(1UL, config_7.sizeInBytes());
}

TEST(FrameParamConfigTest, sizeInBytes_8bits)
{
    FrameParamConfig config_8{"TEST_PARAM", 8, 0, 0.0, 0.0, ByteOrder::BigEndian};
    ASSERT_EQ(1UL, config_8.sizeInBytes());
}

TEST(FrameParamConfigTest, sizeInBytes_9bits)
{
    FrameParamConfig config_9{"TEST_PARAM", 9, 0, 0.0, 0.0, ByteOrder::BigEndian};
    ASSERT_EQ(2UL, config_9.sizeInBytes());
}

TEST(FrameParamConfigTest, sizeInBytes_16bits)
{
    FrameParamConfig config_16{"TEST_PARAM", 16, 0, 0.0, 0.0, ByteOrder::BigEndian};
    ASSERT_EQ(2UL, config_16.sizeInBytes());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
