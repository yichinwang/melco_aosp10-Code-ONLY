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

class GeneralCameraStateProviderTest : public ::testing::Test {
protected:
    std::shared_ptr<MockICameraControl> mControl{std::make_shared<MockICameraControl>()};
    MockIStateSelector mSelector;
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mEventPusher{
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>()};
    std::shared_ptr<MockICameraModeContext> mNotifier{std::make_shared<MockICameraModeContext>()};

    GeneralCameraStateProvider mStateProvider{
        ECameraTarget::MainCam, CamType::CT_DRVC, mControl, mSelector,
        mEventPusher,           mNotifier,        mNotifier};
};

TEST_F(GeneralCameraStateProviderTest, getStates)
{
    auto abstractState = mStateProvider.provideState(CameraControllerState::INITIAL);
    EXPECT_TRUE(abstractState);
    // this call is needed to retrieve already created state and cover all branches
    abstractState = mStateProvider.provideState(CameraControllerState::INITIAL);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REV_PENDING_CI_CAMSYS);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::PENDING_CAMSYS);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REV_PENDING_CAMSYS);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::PENDING_CI);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::ACTIVATED);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REV_PENDING_CI);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REVERSE);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::MANUAL);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::DIAG);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::ENG);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::DIAG_AND_REVERSE);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::ENG_AND_REVERSE);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::CHATTERING);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::BEDEXT);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::BEDEXT_INITIAL);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::BEDEXT_PENDING_CI);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::BEDEXT_PENDING_CAMSYS);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REV_BEDEXT);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REV_BEDEXT_PENDING_CI);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::REV_BEDEXT_PENDING_CAMSYS);
    EXPECT_TRUE(abstractState);

    abstractState =
        mStateProvider.provideState(CameraControllerState::REV_BEDEXT_PENDING_CI_CAMSYS);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::SUSPEND_REVERSE);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::SUSPEND_MANUAL);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::CHATTERING_AND_OPTIONAL);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::DIAG_AND_BEDEXT);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::DIAG_AND_REVERSE_AND_BEDEXT);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::ENG_AND_BEDEXT);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(CameraControllerState::ENG_AND_REVERSE_AND_BEDEXT);
    EXPECT_TRUE(abstractState);

    abstractState = mStateProvider.provideState(static_cast<CameraControllerState>(-2));
    EXPECT_FALSE(abstractState);
}
