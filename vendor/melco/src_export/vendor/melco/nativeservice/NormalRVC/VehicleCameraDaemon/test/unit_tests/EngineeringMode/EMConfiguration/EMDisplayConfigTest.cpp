/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <memory>

#include "EngineeringMode/DisplayControl/MockIDisplayControl.h"
#include "EngineeringMode/EMConfiguration/EMDisplayConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::make_shared;
using std::shared_ptr;

class EMDisplayConfigTest : public ::testing::Test {
protected:
    EMDisplayConfig ddc;

    const int mDisplayResolutionWidth = 1100;
    const int mDisplayResolutionHeight = 1010;

    shared_ptr<MockIDisplayControl> mDisplayControl = make_shared<MockIDisplayControl>();
};

TEST_F(EMDisplayConfigTest, AccessDisplayControl)
{
    ddc.setDisplayControl(mDisplayControl);
    auto retDisplayControl = ddc.getDisplayControl();

    ASSERT_EQ(mDisplayControl, retDisplayControl.lock());
}

TEST_F(EMDisplayConfigTest, AccessDisplayResolution)
{
    ddc.setDisplayResolution(mDisplayResolutionWidth, mDisplayResolutionHeight);
    auto retDisplayResolutionWidth = ddc.getDisplayResolutionWidth();
    auto retDisplayResolutionHeight = ddc.getDisplayResolutionHeight();

    EXPECT_EQ(mDisplayResolutionWidth, retDisplayResolutionWidth);
    EXPECT_EQ(mDisplayResolutionHeight, retDisplayResolutionHeight);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
