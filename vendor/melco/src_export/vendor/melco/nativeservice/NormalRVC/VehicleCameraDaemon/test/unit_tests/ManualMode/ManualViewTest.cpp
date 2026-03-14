/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualMode/ManualView.h"

#include "AutomaticMode/MockIDelayChecker.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "CpuComInteraction/DisplayView/Data/CameraViewData/EDisplayView.h"
#include "ServiceProvider/DisplayViewSynchronizer/MockIViewSynchronizer.h"

#include <com/mitsubishielectric/ahu/normalrvc/BnNormalRVCService.h>

#include "Base/Dispatcher/MockIDispatcher.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "ServiceProvider/CameraStatusSubscription/MockICameraStatusSubscription.h"

#include <cstring>
#include <gtest/gtest.h>
#include <memory>

namespace com::mitsubishielectric::ahu::normalrvc {

using testing::_;
using testing::Return;
using testing::Values;

struct MVSTestParams {
    int32_t CAMERA_VIEW;
    ECameraDisplaySts mDisplaySts;
};

namespace {
const int WRONG_CAMERA_TYPE = -1;
}

class ManualViewTestContext {
protected:
    std::shared_ptr<MockICameraActor> mActor{std::make_shared<MockICameraActor>()};
    std::shared_ptr<MockICameraSwitchController> mCameraSwitchController{
        std::make_shared<MockICameraSwitchController>()};
    std::shared_ptr<MockIDispatcher> mDispatcher{std::make_shared<MockIDispatcher>()};
    MockICameraTypeProvider mConfigProvider;
    MockICameraStatusSubscription mCameraStatusSubscription{mDispatcher, mConfigProvider};
    MockIDelayChecker mDelayChecker;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    ManualView mManualView{mActor,
                           mCameraSwitchController,
                           mCameraStatusSubscription,
                           mDelayChecker,
                           mCameraModeContext,
                           mCameraModeContext,
                           mCameraModeContext,
                           mCameraModeContext};
};

class ManualViewTest
    : public ManualViewTestContext
    , public testing::Test {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mActor);

        EXPECT_CALL(*mCameraModeContext, isReverseDebDelayActivated())
            .WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isAutoModeCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isChatteringCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isHighSpeedTimerCompleting())
            .WillRepeatedly(Return(false));
    }
};

class ManualViewTestStart
    : public ManualViewTestContext
    , public testing::TestWithParam<std::tuple<bool, bool, bool, bool, bool>> {
protected:
    enum {
        IS_REVERSE_DEB_DELAY_ACTIVATED_FLAG = 0,
        IS_AUTO_MODE_COMPLETING_FLAG,
        IS_CHATTERING_COMPLETING_FLAG,
        IS_HIGH_SPEED_TIMER_COMPLETING_FLAG,
        IS_VALID_TARGET_CAMERA_FLAG,
    };

    void SetUp() override { ASSERT_TRUE(mActor); }
};

TEST_F(ManualViewTest, stop_isDelayOn_false)
{
    EXPECT_CALL(*mActor, disable());
    EXPECT_CALL(mDelayChecker, isDelayOn()).WillOnce(Return(false));
    mManualView.stop();
}

TEST_F(ManualViewTest, stop_isDelayOn_true)
{
    EXPECT_CALL(*mActor, disable()).Times(0);
    EXPECT_CALL(mDelayChecker, isDelayOn()).WillOnce(Return(true));
    mManualView.stop();
}

TEST_F(ManualViewTest, displayModeRequested)
{
    EXPECT_CALL(*mCameraSwitchController, isTargetCameraAlreadyStarted()).WillOnce(Return(true));

    EXPECT_CALL(*mActor, enable());
    mManualView.start(INormalRVCService::CAMERA_VIEW_REAR);
}

TEST_F(ManualViewTest, request_start_repeatedly)
{
    EXPECT_CALL(*mActor, enable()).Times(0);
    mManualView.start(INormalRVCService::CAMERA_VIEW_REAR);
}

TEST_F(ManualViewTest, start_blocked_by_another_camera_starting_activity)
{
    EXPECT_CALL(*mActor, enable()).Times(0);
    mManualView.start(INormalRVCService::CAMERA_VIEW_REAR);
}

TEST_P(ManualViewTestStart, testStartRejecting)
{
    EXPECT_CALL(*mActor, enable()).Times(0);

    EXPECT_CALL(*mCameraModeContext, isReverseDebDelayActivated())
        .WillRepeatedly(Return(std::get<IS_REVERSE_DEB_DELAY_ACTIVATED_FLAG>(GetParam())));
    EXPECT_CALL(*mCameraModeContext, isAutoModeCompleting())
        .WillRepeatedly(Return(std::get<IS_AUTO_MODE_COMPLETING_FLAG>(GetParam())));
    EXPECT_CALL(*mCameraModeContext, isChatteringCompleting())
        .WillRepeatedly(Return(std::get<IS_CHATTERING_COMPLETING_FLAG>(GetParam())));
    EXPECT_CALL(*mCameraModeContext, isHighSpeedTimerCompleting())
        .WillRepeatedly(Return(std::get<IS_HIGH_SPEED_TIMER_COMPLETING_FLAG>(GetParam())));

    if (std::get<IS_VALID_TARGET_CAMERA_FLAG>(GetParam())) {
        EXPECT_CALL(*mCameraSwitchController, getTargetCamera())
            .WillRepeatedly(Return(ECameraTarget::MainCam));
        EXPECT_CALL(mCameraStatusSubscription, sendCameraStatus(ECameraEvent::ECameraBlocked));
    }
    else {
        EXPECT_CALL(*mCameraSwitchController, getTargetCamera())
            .WillRepeatedly(Return(ECameraTarget::NONE));
        EXPECT_CALL(mCameraStatusSubscription, sendCameraStatus(ECameraEvent::ECameraDeactivated));
    }

    EXPECT_TRUE(mManualView.start(INormalRVCService::CAMERA_VIEW_REAR));
}

INSTANTIATE_TEST_CASE_P(
    ManualViewTestStartRejecting,
    ManualViewTestStart,
    testing::Values(
        // +RevDebDelay, -AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(true, false, false, false, false),
        // +RevDebDelay, -AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(true, false, false, false, true),
        // -RevDebDelay, +AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(false, true, false, false, false),
        // -RevDebDelay, +AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(false, true, false, false, true),
        // -RevDebDelay, -AutoModeCompl, +ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(false, false, true, false, false),
        // -RevDebDelay, -AutoModeCompl, +ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(false, false, true, false, true),
        // -RevDebDelay, -AutoModeCompl, -ChattCompl, +HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(false, false, false, true, false),
        // -RevDebDelay, -AutoModeCompl, -ChattCompl, +HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(false, false, false, true, true)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
