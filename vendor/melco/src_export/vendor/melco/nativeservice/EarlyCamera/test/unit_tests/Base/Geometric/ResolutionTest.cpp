/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/Geometric/Resolution.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class ResolutionTest : public ::testing::Test {
public:
};

TEST_F(ResolutionTest, ResolutionTestCaseEqual)
{
    Resolution16_t fisrtvalue(100, 200);
    Resolution16_t secondvalue(100, 200);

    EXPECT_EQ(fisrtvalue, secondvalue);
}

TEST_F(ResolutionTest, ResolutionTestCaseNotEqual)
{
    Resolution16_t fisrtvalue(100, 200);
    Resolution16_t secondvalue(200, 100);

    EXPECT_NE(fisrtvalue, secondvalue);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
