/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/SwitchController/Controls/SwitchCameraControlBase.h"
#include "Camera/SwitchController/MockICameraActorProvider.h"

#include <gtest/gtest.h>

using namespace testing;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class SwitchCameraControlBaseTest : public Test {
protected:
    std::shared_ptr<MockICameraActorProvider> mCameraActorProvider =
        std::make_shared<MockICameraActorProvider>();
    std::shared_ptr<MockICameraActorProvider> mNullCameraActorProvider{nullptr};
    SwitchCameraControlBase mSwitchCameraControlBase;
};

TEST_F(SwitchCameraControlBaseTest, PositiveCase)
{
    EXPECT_TRUE(mSwitchCameraControlBase.putCamera(ECameraTarget::MainCam, mCameraActorProvider));
    EXPECT_TRUE(mSwitchCameraControlBase.putCamera(ECameraTarget::MainCam, mCameraActorProvider));
}

TEST_F(SwitchCameraControlBaseTest, NegativeCase)
{
    EXPECT_FALSE(mSwitchCameraControlBase.putCamera(ECameraTarget::NONE, mCameraActorProvider));
    EXPECT_FALSE(
        mSwitchCameraControlBase.putCamera(ECameraTarget::MainCam, mNullCameraActorProvider));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
