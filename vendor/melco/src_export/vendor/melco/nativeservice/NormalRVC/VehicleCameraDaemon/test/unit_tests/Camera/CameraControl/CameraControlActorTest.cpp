/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/CameraControlActor.h"
#include "Camera/CameraControl/MockICameraModeController.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class CameraControlActorTest : public ::testing::Test {
protected:
    const CameraMode mode{CameraMode::REVERSE};
    const bool result{false};

    CameraControlActorTest()
        : mActor{mController, mode}
    {
    }

    MockICameraModeController mController;
    CameraControlActor mActor;
};

TEST_F(CameraControlActorTest, enable)
{
    EXPECT_CALL(mController, enable(mode)).WillOnce(Return(result));
    EXPECT_EQ(mActor.enable(), result);
}

TEST_F(CameraControlActorTest, disable)
{
    EXPECT_CALL(mController, disable(mode)).WillOnce(Return(result));
    EXPECT_EQ(mActor.disable(), result);
}
