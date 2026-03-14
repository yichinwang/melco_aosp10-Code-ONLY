/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/Geometric/ClippingRect.h"
#include "Base/Geometric/Resolution.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class ClippingRectTest : public ::testing::Test {
public:
};

TEST_F(ClippingRectTest, Zero)
{
    ClippingRect zero;
    Resolution16_t screenSize(100, 200);

    Resolution16_t result = zero.getClippedSize(screenSize);

    EXPECT_EQ(result, screenSize);
}

TEST_F(ClippingRectTest, CanCrop)
{
    ClippingRect inResolution(10, 10, 10, 10);
    Resolution16_t screenSize(100, 200);

    Resolution16_t result = inResolution.getClippedSize(screenSize);

    EXPECT_EQ(result.height, screenSize.height - 20);
    EXPECT_EQ(result.width, screenSize.width - 20);
}

TEST_F(ClippingRectTest, TooBigCrop)
{
    ClippingRect inResolution(100, 100, 100, 100);
    Resolution16_t screenSize(100, 200);

    Resolution16_t result = inResolution.getClippedSize(screenSize);

    EXPECT_EQ(result, screenSize);
}

TEST_F(ClippingRectTest, CropToZero)
{
    ClippingRect inResolution(100, 50, 100, 50);
    Resolution16_t screenSize(100, 200);

    Resolution16_t result = inResolution.getClippedSize(screenSize);

    EXPECT_EQ(result, screenSize);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
