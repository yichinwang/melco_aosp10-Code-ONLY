#include "Base/GreaterOrEqualLimit.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
const int limit = 50;
const int VSOValue = 0xFFFF;
}  // namespace

class GreaterOrEqualLimitTest : public ::testing::Test {
protected:
    GreaterOrEqualLimitTest()
        : mChecker{limit, VSOValue}
    {
    }

protected:
    GreaterOrEqualLimit mChecker;
};

TEST_F(GreaterOrEqualLimitTest, comparision)
{
    EXPECT_TRUE(mChecker.check({limit + 1, 0}));
    EXPECT_TRUE(mChecker.check({limit, 0}));

    EXPECT_FALSE(mChecker.check({limit, VSOValue}));
    EXPECT_FALSE(mChecker.check({limit - 1, 0}));
}
