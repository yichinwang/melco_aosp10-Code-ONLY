/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualMode/ManualViewSmart.h"
#include "AutomaticMode/MockIDelayChecker.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/ECameraTarget.h"
#include "Camera/EventQueue/EventTypes/ECameraEvent.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "CpuComInteraction/DisplayView/Data/CameraViewData/EDisplayView.h"
#include "ServiceProvider/CameraStatusSubscription/MockICameraStatusSubscription.h"
#include "ServiceProvider/DisplayViewSynchronizer/MockIViewSynchronizer.h"
#include "gtest/gtest-param-test.h"
#include <com/mitsubishielectric/ahu/normalrvc/BnNormalRVCService.h>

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

class ManualViewSmartTestContext {
protected:
    std::shared_ptr<MockIViewSynchronizer> mSynchronizer{std::make_shared<MockIViewSynchronizer>()};
    std::shared_ptr<MockICameraActor> mActor{std::make_shared<MockICameraActor>()};
    std::shared_ptr<MockICameraSwitchController> mCameraSwitchController{
        std::make_shared<MockICameraSwitchController>()};
    std::shared_ptr<MockIDispatcher> mDispatcher{std::make_shared<MockIDispatcher>()};
    MockICameraTypeProvider mConfigProvider;
    MockICameraStatusSubscription mCameraStatusSubscription{mDispatcher, mConfigProvider};
    MockIDelayChecker mDelayChecker;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    ManualViewSmart mManualViewSmart{mSynchronizer,           mActor,
                                     mCameraSwitchController, mCameraStatusSubscription,
                                     mDelayChecker,           mCameraModeContext,
                                     mCameraModeContext,      mCameraModeContext,
                                     mCameraModeContext};
};

class ManualViewSmartTest
    : public ManualViewSmartTestContext
    , public testing::Test {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mActor);
        ASSERT_TRUE(mSynchronizer);

        EXPECT_CALL(*mCameraModeContext, isReverseDebDelayActivated())
            .WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isAutoModeCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isChatteringCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isHighSpeedTimerCompleting())
            .WillRepeatedly(Return(false));
    }
};

class ManualViewSmartTestStart
    : public ManualViewSmartTestContext
    , public testing::TestWithParam<std::tuple<bool, bool, bool, bool, bool>> {
protected:
    enum {
        IS_REVERSE_DEB_DELAY_ACTIVATED_FLAG = 0,
        IS_AUTO_MODE_COMPLETING_FLAG,
        IS_CHATTERING_COMPLETING_FLAG,
        IS_HIGH_SPEED_TIMER_COMPLETING_FLAG,
        IS_VALID_TARGET_CAMERA_FLAG,
    };

    void SetUp() override
    {
        ASSERT_TRUE(mActor);
        ASSERT_TRUE(mSynchronizer);
    }
};

class ManualViewSmartTestDisplayMode
    : public ManualViewSmartTestContext
    , public testing::TestWithParam<MVSTestParams> {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mActor);
        ASSERT_TRUE(mSynchronizer);

        EXPECT_CALL(*mCameraModeContext, isReverseDebDelayActivated())
            .WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isAutoModeCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isChatteringCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isHighSpeedTimerCompleting())
            .WillRepeatedly(Return(false));
    }
};

TEST_F(ManualViewSmartTest, stop_isDelayOn_false)
{
    EXPECT_CALL(*mActor, disable());
    EXPECT_CALL(mDelayChecker, isDelayOn()).WillOnce(Return(false));
    mManualViewSmart.stop();
}

TEST_F(ManualViewSmartTest, stop_isDelayOn_true)
{
    EXPECT_CALL(*mActor, disable()).Times(0);
    EXPECT_CALL(mDelayChecker, isDelayOn()).WillOnce(Return(true));
    mManualViewSmart.stop();
}

TEST_F(ManualViewSmartTest, displayModeRequested)
{
    EXPECT_CALL(*mSynchronizer, requestView(INormalRVCService::CAMERA_VIEW_REAR))
        .WillOnce(Return(true));

    EXPECT_CALL(*mActor, enable()).WillOnce(Return(true));
    mManualViewSmart.start(INormalRVCService::CAMERA_VIEW_REAR);
}

TEST_F(ManualViewSmartTest, requestWrongType)
{
    EXPECT_CALL(*mSynchronizer, requestView(WRONG_CAMERA_TYPE)).WillOnce(Return(false));

    EXPECT_CALL(*mActor, enable()).Times(0);
    EXPECT_CALL(*mCameraSwitchController, getTargetCamera())
        .WillRepeatedly(Return(ECameraTarget::NONE));
    EXPECT_CALL(mCameraStatusSubscription, sendCameraStatus(ECameraEvent::ECameraDeactivated));

    mManualViewSmart.start(WRONG_CAMERA_TYPE);
}

TEST_P(ManualViewSmartTestDisplayMode, displayModeTimeout)
{
    MVSTestParams params = GetParam();

    EXPECT_CALL(*mSynchronizer, requestView(params.CAMERA_VIEW)).WillOnce(Return(true));

    EXPECT_CALL(*mActor, enable()).WillOnce(Return(true));
    mManualViewSmart.start(params.CAMERA_VIEW);
}

INSTANTIATE_TEST_CASE_P(
    MVSTestParamsInstantiate,
    ManualViewSmartTestDisplayMode,
    Values(MVSTestParams{INormalRVCService::CAMERA_VIEW_REAR, ECameraDisplaySts::VIEW_2},
           MVSTestParams{INormalRVCService::CAMERA_VIEW_FRONT_FACING, ECameraDisplaySts::VIEW_3},
           MVSTestParams{INormalRVCService::CAMERA_VIEW_SURROUND, ECameraDisplaySts::VIEW_1}));

TEST_P(ManualViewSmartTestStart, testStartRejecting)
{
    EXPECT_CALL(*mSynchronizer, requestView(INormalRVCService::CAMERA_VIEW_REAR)).Times(0);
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

    EXPECT_TRUE(mManualViewSmart.start(INormalRVCService::CAMERA_VIEW_REAR));
}

INSTANTIATE_TEST_CASE_P(
    ManualViewSmartTestStartRejecting,
    ManualViewSmartTestStart,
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
