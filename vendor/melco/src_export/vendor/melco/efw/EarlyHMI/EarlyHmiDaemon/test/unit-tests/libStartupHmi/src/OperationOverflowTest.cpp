#include "OperationOverflow.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

namespace overflow = lib::overflow;

typedef int16_t test_t;

TEST(libStartupHMI, testIsAddFalse)
{
    test_t val1 = 40;
    test_t val2 = 100;
    test_t result = 0;

    EXPECT_FALSE(overflow::isAdd(val1, val2, result));
    EXPECT_EQ(result, 140);
}

TEST(libStartupHMI, testIsAddTrue)
{
    test_t val1 = 230;
    test_t val2 = 32567;
    test_t result = 0;

    EXPECT_TRUE(overflow::isAdd(val1, val2, result));
}

TEST(libStartupHMI, testIsSubFalse)
{
    test_t val1 = 100;
    test_t val2 = 40;
    test_t result = 0;

    EXPECT_FALSE(overflow::isSub(val1, val2, result));
    EXPECT_EQ(result, 60);

    test_t val3 = 100;
    test_t val4 = 40;
    EXPECT_FALSE(overflow::isSub(val3, val4, val3));
    EXPECT_EQ(val3, 60);
}

TEST(libStartupHMI, testIsSubTrue)
{
    test_t val1 = -32468;
    test_t val2 = 400;
    test_t result = 0;

    EXPECT_TRUE(overflow::isSub(val1, val2, result));
}

TEST(libStartupHMI, testIsMulFalse)
{
    test_t val1 = 17;
    test_t val2 = 15;
    test_t result = 0;

    EXPECT_FALSE(overflow::isMul(val1, val2, result));
    EXPECT_EQ(result, 255);
}

TEST(libStartupHMI, testIsMulTrue)
{
    test_t val1 = 17;
    test_t val2 = 5000;
    test_t result = 0;

    EXPECT_TRUE(overflow::isMul(val1, val2, result));
}

TEST(libStartupHMI, testIsLShiftTrue)
{
    test_t val1 = 5;
    test_t val2 = 1;
    test_t result = 0;

    EXPECT_TRUE(overflow::isLShift(val1, val2, result));
    EXPECT_EQ(result, 10);
}

TEST(libStartupHMI, testIsLShiftFalse)
{
    test_t val1 = 5;
    test_t val2 = 24;
    test_t result = 0;

    EXPECT_FALSE(overflow::isLShift(val1, val2, result));
}

TEST(libStartupHMI, testIsLShift_val2IsNegative)
{
    test_t val1 = 5;
    test_t val2 = -1;
    test_t result = 0;

    EXPECT_FALSE(overflow::isLShift(val1, val2, result));
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
