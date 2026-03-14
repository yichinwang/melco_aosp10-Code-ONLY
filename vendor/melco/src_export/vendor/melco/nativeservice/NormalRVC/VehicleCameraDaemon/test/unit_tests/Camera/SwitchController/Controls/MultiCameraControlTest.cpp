/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/SwitchController/Controls/MultiCameraControl.h"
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

class MultiCameraControlTest : public Test {
protected:
    std::shared_ptr<MockICameraActor> mCameraActor = std::make_shared<MockICameraActor>();
    std::shared_ptr<MockICameraActorProvider> mCameraActorProvider =
        std::make_shared<MockICameraActorProvider>();
    MockICameraSwithControl mCameraSwitchControl;
    MultiCameraControl mMultiCameraControl{mCameraSwitchControl};
};

TEST_F(MultiCameraControlTest, PositiveCase)
{
    EXPECT_CALL(*mCameraActorProvider, getCameraActor(_))
        .WillOnce(Return(mCameraActor))
        .WillOnce(Return(mCameraActor));
    EXPECT_CALL(*mCameraActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(*mCameraActor, disable()).WillOnce(Return(true));
    EXPECT_TRUE(mMultiCameraControl.putCamera(ECameraTarget::MainCam, mCameraActorProvider));
    EXPECT_TRUE(mMultiCameraControl.enable(CameraMode::ENG));
    EXPECT_TRUE(mMultiCameraControl.disable(CameraMode::ENG));
}

TEST_F(MultiCameraControlTest, NegativeCase)
{
    EXPECT_TRUE(mMultiCameraControl.enable(CameraMode::ENG));
    EXPECT_TRUE(mMultiCameraControl.disable(CameraMode::ENG));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
