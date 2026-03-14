/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Camera/CameraControl/CameraModeController.h"
#include "Camera/CameraControl/MockICameraModeController.h"
#include "Camera/CameraControl/MockIStatesManager.h"
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

using ::testing::Return;

class CameraModeControllerTest : public ::testing::Test {
protected:
    CameraModeControllerTest()
        : mMode{CameraMode::MANUAL}
        , mStatesManager{std::make_shared<MockIStatesManager>()}
    {
    }

    void configureValidCases()
    {
        ASSERT_TRUE(mStatesManager);
        mState = std::make_shared<MockICameraModeController>();
        EXPECT_CALL(*mStatesManager, obtainState(CameraControllerState::INITIAL))
            .WillOnce(Return(mState));
        mController.setStatesManager(mStatesManager);
    }

protected:
    const CameraMode mMode;

    std::shared_ptr<MockICameraModeController> mState;
    CameraModeController mController{ECameraTarget::MainCam};
    std::shared_ptr<MockIStatesManager> mStatesManager;
};

TEST_F(CameraModeControllerTest, EmptyController_enable)
{
    EXPECT_FALSE(mController.enable(mMode));
}

TEST_F(CameraModeControllerTest, EmptyController_disable)
{
    EXPECT_FALSE(mController.disable(mMode));
}

TEST_F(CameraModeControllerTest, EmptyController_setState)
{
    EXPECT_FALSE(mController.setState(CameraControllerState::REVERSE));
}

TEST_F(CameraModeControllerTest, enableSuccess)
{
    configureValidCases();
    EXPECT_CALL(*mState, enable(mMode)).WillOnce(Return(true));
    EXPECT_TRUE(mController.enable(mMode));
}

TEST_F(CameraModeControllerTest, enableFailure)
{
    configureValidCases();
    EXPECT_CALL(*mState, enable(mMode)).WillOnce(Return(false));
    EXPECT_FALSE(mController.enable(mMode));
}

TEST_F(CameraModeControllerTest, disableSuccess)
{
    configureValidCases();
    EXPECT_CALL(*mState, disable(mMode)).WillOnce(Return(true));
    EXPECT_TRUE(mController.disable(mMode));
}

TEST_F(CameraModeControllerTest, disableFailure)
{
    configureValidCases();
    EXPECT_CALL(*mState, disable(mMode)).WillOnce(Return(false));
    EXPECT_FALSE(mController.disable(mMode));
}

TEST_F(CameraModeControllerTest, setStateSuccess)
{
    configureValidCases();
    EXPECT_CALL(*mStatesManager, obtainState(CameraControllerState::REVERSE))
        .WillOnce(Return(mState));
    EXPECT_TRUE(mController.setState(CameraControllerState::REVERSE));
}

TEST_F(CameraModeControllerTest, setStateFailure)
{
    configureValidCases();
    EXPECT_CALL(*mStatesManager, obtainState(CameraControllerState::REVERSE))
        .WillOnce(Return(nullptr));
    EXPECT_FALSE(mController.setState(CameraControllerState::REVERSE));
}
