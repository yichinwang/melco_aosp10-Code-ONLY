/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_170620_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_170620_H_

#include "Camera/CameraControl/CameraModeController.h"
#include "Camera/CameraControl/IStatesManager.h"
#include "Camera/EventQueue/EventTypes/ECameraEvent.h"

#include "Camera/CameraControl/MockICameraControl.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraControl/MockIStateSelector.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include <thread>

#include <gtest/gtest.h>

using namespace ::testing;
using namespace std::chrono_literals;

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {
const ECameraTarget targetCamera{ECameraTarget::MainCam};
const CamType cameraType{CamType::CT_SVC};
const CarlineType carlineType{CarlineType::CL_DT};
}  // namespace

class CACDF_170620 {
public:
    CACDF_170620() {}

    void setUpSequence()
    {
        mCameraModeController.setStatesManager(mStatesManager);

        EXPECT_TRUE(mCameraModeController.setState(CameraControllerState::REVERSE));

        EXPECT_TRUE(mCameraModeController.enable(CameraMode::REVERSE));  // activate SVC by reverse

        EXPECT_CALL(mSelector, setState(CameraControllerState::REVERSE_FFC))
            .Times(1)
            .WillRepeatedly(Return(true))
            .RetiresOnSaturation();

        EXPECT_TRUE(mCameraModeController.enable(CameraMode::FFC_VIEW));

        EXPECT_TRUE(mCameraModeController.setState(CameraControllerState::REVERSE_FFC));

        EXPECT_TRUE(mCameraModeController.enable(CameraMode::MANUAL));  // open FFC by icon

        EXPECT_CALL(mSelector, setState(CameraControllerState::REVERSE))
            .Times(1)
            .WillRepeatedly(Return(true))
            .RetiresOnSaturation();

        EXPECT_TRUE(mCameraModeController.disable(CameraMode::FFC_VIEW));  // back to SVC screen
    }

private:
    CameraModeController mCameraModeController{targetCamera};
    std::shared_ptr<MockICameraControl> mControl{std::make_shared<MockICameraControl>()};
    MockIStateSelector mSelector;
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mEventPusher{
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>()};
    std::shared_ptr<MockICameraModeContext> mNotifier{std::make_shared<MockICameraModeContext>()};
    std::shared_ptr<IStatesManager> mStatesManager{createStatesManager(targetCamera,
                                                                       cameraType,
                                                                       carlineType,
                                                                       mControl,
                                                                       mSelector,
                                                                       mEventPusher,
                                                                       mNotifier,
                                                                       mNotifier)};
};

TEST(CACDF_170620, test)
{
    CACDF_170620 testSuite;

    testSuite.setUpSequence();
}

};  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_170620_H_
