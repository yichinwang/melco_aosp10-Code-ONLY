/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Camera/CameraControl/GeneralCameraStateProvider.h"
#include "Camera/CameraControl/MockICameraControl.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraControl/MockIStateSelector.h"
#include "Camera/EventQueue/EventTypes/ECameraEvent.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"

#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

using ::testing::Return;

class InitialCameraStateTest : public ::testing::Test {
protected:
    void SetUp() override
    {
        mState = mStateProvider.provideState(CameraControllerState::INITIAL);
        ASSERT_TRUE(mState);
    }

protected:
    std::shared_ptr<MockICameraControl> mControl{std::make_shared<MockICameraControl>()};
    MockIStateSelector mStateSelector;
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mEventPusher{
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>()};
    std::shared_ptr<MockICameraModeContext> mNotifier{std::make_shared<MockICameraModeContext>()};

    GeneralCameraStateProvider mStateProvider{
        ECameraTarget::MainCam, CamType::CT_DRVC, mControl, mStateSelector,
        mEventPusher,           mNotifier,        mNotifier};

    ICameraModeControllerPtr mState;
};

TEST_F(InitialCameraStateTest, enableFromWrongModes)
{
    EXPECT_FALSE(mState->enable(CameraMode::CHATTERING));
    EXPECT_FALSE(mState->enable(CameraMode::MANUAL));
}

TEST_F(InitialCameraStateTest, enableFromIgnitionSuccess)
{
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::PENDING_CAMSYS))
        .WillOnce(Return(true));

    EXPECT_TRUE(mState->enable(CameraMode::CAM_IGN));
}

TEST_F(InitialCameraStateTest, enableFromIgnitionFailToChangeState)
{
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::PENDING_CAMSYS))
        .WillOnce(Return(false));

    EXPECT_FALSE(mState->enable(CameraMode::CAM_IGN));
}

TEST_F(InitialCameraStateTest, enableFromReverseSuccess)
{
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::REV_PENDING_CI_CAMSYS))
        .WillOnce(Return(true));

    EXPECT_TRUE(mState->enable(CameraMode::REVERSE));
}

TEST_F(InitialCameraStateTest, enableFromReverseFailToChangeState)
{
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::REV_PENDING_CI_CAMSYS))
        .WillOnce(Return(false));

    EXPECT_FALSE(mState->enable(CameraMode::REVERSE));
}

TEST_F(InitialCameraStateTest, enableFromServiceSuccess)
{
    EXPECT_CALL(*mControl, activate()).Times(1);

    EXPECT_CALL(mStateSelector, setState(CameraControllerState::PENDING_CI)).WillOnce(Return(true));

    EXPECT_TRUE(mState->enable(CameraMode::CAM_SYS));
}

TEST_F(InitialCameraStateTest, enableFromServiceFailToChangeState)
{
    EXPECT_CALL(*mControl, activate()).Times(1);

    EXPECT_CALL(mStateSelector, setState(CameraControllerState::PENDING_CI))
        .WillOnce(Return(false));

    EXPECT_FALSE(mState->enable(CameraMode::CAM_SYS));
}

TEST_F(InitialCameraStateTest, stopFromAnyMode)
{
    EXPECT_TRUE(mState->disable(CameraMode::REVERSE));
    EXPECT_TRUE(mState->disable(CameraMode::MANUAL));
    EXPECT_TRUE(mState->disable(CameraMode::DIAG));
    EXPECT_TRUE(mState->disable(CameraMode::ENG));
    EXPECT_TRUE(mState->disable(CameraMode::CAM_IGN));
    EXPECT_TRUE(mState->disable(CameraMode::CHATTERING));
    EXPECT_TRUE(mState->disable(CameraMode::CAM_SYS));
}
