/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Camera/CameraControl/CameraState/CameraState.h"
#include "Camera/EventQueue/EventTypes/ECameraEvent.h"

#include "Camera/CameraControl/MockIStateSelector.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"

#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

using ::testing::_;
using ::testing::Return;

class CameraStateTest : public ::testing::Test {
protected:
    void SetUp() override
    {
        auto currentState = CameraControllerState::MANUAL;

        auto activateEventFunc = [& eventQueue = mCameraEventQueue]() {
            eventQueue.putEvent(ECameraEvent::ECameraActivated);
        };

        auto deactivateEventFunc = [& eventQueue = mCameraEventQueue]() {
            eventQueue.putEvent(ECameraEvent::ECameraDeactivated);
        };

        std::map<CameraMode, Transfer> enableTransfers = {
            {CameraMode::REVERSE,
             std::make_pair(activateEventFunc, CameraControllerState::REVERSE)},
            {CameraMode::MANUAL, Transfer{{}, currentState}},
            {CameraMode::CAM_IGN, Transfer{{}, currentState}}};

        std::map<CameraMode, Transfer> disableTransfers = {
            {CameraMode::MANUAL,
             std::make_pair(deactivateEventFunc, CameraControllerState::ACTIVATED)},
            {CameraMode::CAM_IGN,
             std::make_pair(deactivateEventFunc, CameraControllerState::PENDING_CI)}};

        mState = std::make_shared<CameraState>(ECameraTarget::MainCam, currentState, mStateSelector,
                                               enableTransfers, disableTransfers);
    }

protected:
    MockIStateSelector mStateSelector;
    MockIEventQueuePusher<ECameraEvent> mCameraEventQueue;

    ICameraStateBasePtr mState;
};

TEST_F(CameraStateTest, enabledFromManualSuccess)
{
    EXPECT_CALL(mStateSelector, setState(_)).Times(0);

    EXPECT_TRUE(mState->enable(CameraMode::MANUAL));
}

TEST_F(CameraStateTest, disableFromManualSuccess)
{
    EXPECT_CALL(mCameraEventQueue, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::ACTIVATED)).WillOnce(Return(true));

    EXPECT_TRUE(mState->disable(CameraMode::MANUAL));
}

TEST_F(CameraStateTest, disableFromManualTransferFails)
{
    EXPECT_CALL(mCameraEventQueue, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::ACTIVATED)).WillOnce(Return(false));

    EXPECT_FALSE(mState->disable(CameraMode::MANUAL));
}

TEST_F(CameraStateTest, enabledFromIgnitionSuccess)
{
    EXPECT_CALL(mStateSelector, setState(_)).Times(0);

    EXPECT_TRUE(mState->enable(CameraMode::CAM_IGN));
}

TEST_F(CameraStateTest, disableFromIgnitionSuccess)
{
    EXPECT_CALL(mCameraEventQueue, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::PENDING_CI)).WillOnce(Return(true));

    EXPECT_TRUE(mState->disable(CameraMode::CAM_IGN));
}

TEST_F(CameraStateTest, disableFromIgnitionTransferFails)
{
    EXPECT_CALL(mCameraEventQueue, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::PENDING_CI))
        .WillOnce(Return(false));

    EXPECT_FALSE(mState->disable(CameraMode::CAM_IGN));
}

TEST_F(CameraStateTest, enableFromReverseSuccess)
{
    EXPECT_CALL(mCameraEventQueue, putEvent(ECameraEvent::ECameraActivated));
    EXPECT_CALL(mStateSelector, setState(CameraControllerState::REVERSE)).WillOnce(Return(true));

    EXPECT_TRUE(mState->enable(CameraMode::REVERSE));
}

TEST_F(CameraStateTest, enableFromOtherFail)
{
    EXPECT_FALSE(mState->enable(CameraMode::DIAG));
    EXPECT_FALSE(mState->enable(CameraMode::ENG));
    EXPECT_FALSE(mState->enable(CameraMode::CHATTERING));
    EXPECT_FALSE(mState->enable(CameraMode::CAM_SYS));
}

TEST_F(CameraStateTest, stopFromOtherFail)
{
    EXPECT_FALSE(mState->disable(CameraMode::DIAG));
    EXPECT_FALSE(mState->disable(CameraMode::ENG));
    EXPECT_FALSE(mState->disable(CameraMode::REVERSE));
    EXPECT_FALSE(mState->disable(CameraMode::CHATTERING));
    EXPECT_FALSE(mState->disable(CameraMode::CAM_SYS));
}
