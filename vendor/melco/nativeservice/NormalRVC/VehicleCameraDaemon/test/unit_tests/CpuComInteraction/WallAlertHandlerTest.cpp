/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/WallAlertHandler.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::vector<EWallAlert> ValidWallAlertHandlerValues{EWallAlert::NoObjectDetected,
                                                          EWallAlert::Arc1,
                                                          EWallAlert::Arc2,
                                                          EWallAlert::Arc3,
                                                          EWallAlert::Arc4,
                                                          EWallAlert::Arc5,
                                                          EWallAlert::Arc6,
                                                          EWallAlert::SNA};
}

class WallAlertHandlerTest : public ::testing::Test {
};

TEST_F(WallAlertHandlerTest, putValidValuesInDataConverter)
{
    WallAlertInnerLeftHandler handler;
    for (const auto& currentValue : ValidWallAlertHandlerValues) {
        std::atomic<EWallAlert> ref_value;
        ASSERT_TRUE(handler.convertData({static_cast<uint8_t>(currentValue), 0, 0, 0}, ref_value));
        ASSERT_EQ(ref_value, currentValue);
    }
}

TEST_F(WallAlertHandlerTest, putInvalidValueInDataConverter)
{
    WallAlertInnerLeftHandler handler;

    std::atomic<EWallAlert> ref_value{EWallAlert::NoObjectDetected};
    ASSERT_FALSE(handler.convertData({8, 0, 0, 0}, ref_value));
    ASSERT_EQ(ref_value, EWallAlert::NoObjectDetected);
}

TEST_F(WallAlertHandlerTest, putEmptyValueInDataConverter)
{
    WallAlertInnerLeftHandler handler;

    std::atomic<EWallAlert> ref_value{EWallAlert::NoObjectDetected};
    ASSERT_FALSE(handler.convertData({}, ref_value));
    ASSERT_EQ(ref_value, EWallAlert::NoObjectDetected);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
