/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/SwitchController/Controls/ChatteringCameraControl.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/SwitchController/MockICameraActorProvider.h"
#include "Camera/SwitchController/MockICameraSwitchControl.h"

#include <gtest/gtest.h>

using namespace testing;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class ChatteringCameraControlTest : public Test {
protected:
    std::shared_ptr<MockICameraActor> mCameraActor = std::make_shared<MockICameraActor>();
    std::shared_ptr<MockICameraActorProvider> mCameraActorProvider =
        std::make_shared<MockICameraActorProvider>();
    MockICameraSwithControl mCameraSwitchControl;
    ChatteringCameraControl mChatteringCameraControl{mCameraSwitchControl};
};

TEST_F(ChatteringCameraControlTest, PositiveCase)
{
    EXPECT_CALL(*mCameraActorProvider, getCameraActor(_))
        .WillOnce(Return(nullptr))
        .WillOnce(Return(nullptr))
        .WillOnce(Return(nullptr))
        .WillOnce(Return(mCameraActor))
        .WillOnce(Return(mCameraActor))
        .WillOnce(Return(mCameraActor));
    EXPECT_CALL(*mCameraActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(*mCameraActor, disable()).WillOnce(Return(true)).WillOnce(Return(true));
    EXPECT_TRUE(mChatteringCameraControl.putCamera(ECameraTarget::MainCam, mCameraActorProvider));
    EXPECT_TRUE(
        mChatteringCameraControl.putCamera(ECameraTarget::OptionCam1, mCameraActorProvider));
    EXPECT_TRUE(mChatteringCameraControl.enable(CameraMode::MANUAL));
    EXPECT_TRUE(mChatteringCameraControl.disable(CameraMode::MANUAL));
    EXPECT_TRUE(mChatteringCameraControl.enable(CameraMode::MANUAL));
    EXPECT_TRUE(mChatteringCameraControl.disable(CameraMode::MANUAL));
}

TEST_F(ChatteringCameraControlTest, NegativeCase)
{
    EXPECT_CALL(*mCameraActorProvider, getCameraActor(_))
        .WillOnce(Return(mCameraActor))
        .WillOnce(Return(mCameraActor));
    EXPECT_CALL(*mCameraActor, enable()).WillOnce(Return(false));
    EXPECT_CALL(*mCameraActor, disable()).WillOnce(Return(false));
    EXPECT_TRUE(mChatteringCameraControl.enable(CameraMode::MANUAL));
    EXPECT_TRUE(mChatteringCameraControl.disable(CameraMode::MANUAL));

    EXPECT_TRUE(mChatteringCameraControl.putCamera(ECameraTarget::MainCam, mCameraActorProvider));
    EXPECT_FALSE(mChatteringCameraControl.enable(CameraMode::MANUAL));
    EXPECT_FALSE(mChatteringCameraControl.disable(CameraMode::MANUAL));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
