/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/IStatesManager.h"
#include "Camera/CameraControl/CameraModeController.h"
#include "Camera/EventQueue/EventTypes/ECameraEvent.h"

#include "Camera/CameraControl/MockICameraControl.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraControl/MockIStateSelector.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"

#include <gtest/gtest.h>

using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class createStatesManagerTest : public ::testing::Test {
protected:
    std::unique_ptr<IStatesManager> createStatesManagerForTest(CarlineType carline)
    {
        return createStatesManager(mTargetCamera, mCameraType, carline, mControl, mSelector,
                                   mEventPusher, mNotifier, mNotifier);
    }

    void testStatesForCarline(CameraModeController& controller, CarlineType carline)
    {
        std::shared_ptr<IStatesManager> statesManager =
            createStatesManager(mTargetCamera, mCameraType, carline, mControl, controller,
                                mEventPusher, mNotifier, mNotifier);
        controller.setStatesManager(statesManager);

        {
            ::testing::InSequence s;
            // INITIAL->PENDING_CI
            EXPECT_CALL(*mControl, activate()).Times(1);
            //->MANUAL

            EXPECT_CALL(*mControl, forceEvent(ECameraRequests::ECameraActivatedManually));
            EXPECT_CALL(*mControl, start()).Times(1);
            //->REVERSE
            EXPECT_CALL(*mEventPusher, putEvent(ECameraEvent::ECameraActivated));
            EXPECT_CALL(*mControl, start()).Times(1);
            //->SWING_CHATTERING
            EXPECT_CALL(*mNotifier, onChatteringActivated());
            // ->ACTIVATED
            EXPECT_CALL(*mControl, stop()).Times(1);
        }

        EXPECT_TRUE(controller.enable(CameraMode::CAM_SYS));       // INITIAL->PENDING_CI
        EXPECT_TRUE(controller.enable(CameraMode::CAM_IGN));       //->ACTIVATED
        EXPECT_TRUE(controller.enable(CameraMode::MANUAL));        //->MANUAL
        EXPECT_TRUE(controller.enable(CameraMode::REVERSE));       //->REVERSE
        EXPECT_TRUE(controller.enable(CameraMode::CHATTERING));    //->SWING
        EXPECT_FALSE(controller.disable(CameraMode::CHATTERING));  // no transfer
    }

protected:
    ECameraTarget mTargetCamera{ECameraTarget::MainCam};
    CamType mCameraType{CamType::CT_DRVC};
    std::shared_ptr<MockICameraControl> mControl{std::make_shared<MockICameraControl>()};
    MockIStateSelector mSelector;
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mEventPusher{
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>()};
    std::shared_ptr<MockICameraModeContext> mNotifier{std::make_shared<MockICameraModeContext>()};
};

TEST_F(createStatesManagerTest, create_states_manager_for_carlines)
{
    // create general state machine states by default
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_UNDEFINED));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_WL));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DT25));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DT));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_RU));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DS));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_D2));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DF));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DJ));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DP));
    EXPECT_TRUE(createStatesManagerForTest(CarlineType::CL_DD));
}
