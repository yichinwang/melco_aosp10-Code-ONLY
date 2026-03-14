/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "display_type.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class DisplayTypeTest : public ::testing::Test {
public:
    DisplayTypeTest() {}

protected:
};

TEST_F(DisplayTypeTest, DisplayTypeEqualityTest)
{
    DisplayType dcsdType1{"dcsd", 1, 2, 3};
    DisplayType dcsdType2{"dcsd", 1, 2, 3};
    EXPECT_TRUE(dcsdType1 == dcsdType2);
}

TEST_F(DisplayTypeTest, getWidthTest)
{
    constexpr auto WIDTH = 10;
    DisplayType dcsdType{"dcsd", WIDTH, 2, 3};
    EXPECT_EQ(dcsdType.getWidth(), WIDTH);
}

TEST_F(DisplayTypeTest, getHeightTest)
{
    constexpr auto HEIGHT = 11;
    DisplayType dcsdType{"dcsd", 1, HEIGHT, 3};
    EXPECT_EQ(dcsdType.getHeight(), HEIGHT);
}

TEST_F(DisplayTypeTest, getAngleTest)
{
    constexpr auto ANGLE = 12;
    DisplayType dcsdType{"dcsd", 1, 2, ANGLE};
    EXPECT_EQ(dcsdType.getAngle(), ANGLE);
}

TEST_F(DisplayTypeTest, operatorBoolTest)
{
    bool displayTypeBoolEmpty = DisplayType{"", 0, 0, 0};
    EXPECT_FALSE(displayTypeBoolEmpty);
    bool displayTypeBoolWidth = DisplayType{"", 10, 0, 0};
    EXPECT_TRUE(displayTypeBoolWidth);
    bool displayTypeBoolHeigth = DisplayType{"", 0, 10, 0};
    EXPECT_TRUE(displayTypeBoolHeigth);
    bool displayTypeBoolAngle = DisplayType{"", 0, 0, 10};
    EXPECT_TRUE(displayTypeBoolAngle);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com