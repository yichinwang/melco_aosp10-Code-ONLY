/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/CameraOptionsManager/CameraOptionsController.h"

#include "Base/Dispatcher/IDispatcher.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/MockSubscriptionBase.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/ECameraTarget.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "ServiceProvider/CameraOptionsManager/MockICameraOptionsStatusSubscription.h"
#include "ServiceProvider/DisplayViewSynchronizer/MockIViewSynchronizer.h"
#include "gtest/gtest-param-test.h"
#include <com/mitsubishielectric/ahu/normalrvc/BnCameraOptionsManager.h>
#include <gtest/gtest.h>
#include <memory>

using ::testing::_;
using ::testing::Return;

namespace com::mitsubishielectric::ahu::normalrvc {

class CameraOptionsControllerTestContext {
public:
    CameraOptionsControllerTestContext()
        : mMockIOptionCamTypeProvider{new MockIOptionCamTypeProvider}
        , mMockICameraSwitchController{new MockICameraSwitchController}
        , mMockIViewSynchronizer{new MockIViewSynchronizer}
        , mCameraOptionsStatusSubscription{std::make_unique<MockICameraOptionsStatusSubscription>(
              mDispatcher)}
        , mCameraModeContext{std::make_shared<MockICameraModeContext>()}
    {
    }

protected:
    std::shared_ptr<MockIOptionCamTypeProvider> mMockIOptionCamTypeProvider;
    std::shared_ptr<MockICameraSwitchController> mMockICameraSwitchController;
    std::shared_ptr<MockIViewSynchronizer> mMockIViewSynchronizer;
    std::shared_ptr<MockIDispatcher> mDispatcher{std::make_shared<MockIDispatcher>()};
    std::unique_ptr<MockICameraOptionsStatusSubscription> mCameraOptionsStatusSubscription;

    std::unique_ptr<CameraOptionsController> mCameraOptionsController;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext;
};

class CameraOptionsControllerTest
    : public CameraOptionsControllerTestContext
    , public testing::Test {
protected:
    void SetUp() override
    {
        ASSERT_NE(mMockIOptionCamTypeProvider, nullptr);
        ASSERT_NE(mMockICameraSwitchController, nullptr);
        ASSERT_NE(mMockIViewSynchronizer, nullptr);

        mCameraOptionsController = std::make_unique<CameraOptionsController>(
            mMockICameraSwitchController, *mMockIOptionCamTypeProvider,
            *mCameraOptionsStatusSubscription, mCameraModeContext, mCameraModeContext,
            mCameraModeContext, mCameraModeContext);
        mCameraOptionsController->setViewSynchronizer(mMockIViewSynchronizer);

        mCameraOptionsController->onIgnStatusChanged(true);

        EXPECT_CALL(*mCameraModeContext, isReverseDebDelayActivated())
            .WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isAutoModeCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isChatteringCompleting()).WillRepeatedly(Return(false));
        EXPECT_CALL(*mCameraModeContext, isHighSpeedTimerCompleting())
            .WillRepeatedly(Return(false));
    }
};

class CameraOptionsControllerTestStart
    : public CameraOptionsControllerTestContext
    , public testing::TestWithParam<std::tuple<bool, bool, bool, bool, bool, bool>> {
protected:
    enum {
        IS_IGNITION_ON_FLAG = 0,
        IS_REVERSE_DEB_DELAY_ACTIVATED_FLAG,
        IS_AUTO_MODE_COMPLETING_FLAG,
        IS_CHATTERING_COMPLETING_FLAG,
        IS_HIGH_SPEED_TIMER_COMPLETING_FLAG,
        IS_VALID_TARGET_CAMERA_FLAG,
    };

    void SetUp() override
    {
        ASSERT_NE(mMockIOptionCamTypeProvider, nullptr);
        ASSERT_NE(mMockICameraSwitchController, nullptr);
        ASSERT_NE(mMockIViewSynchronizer, nullptr);

        mCameraOptionsController = std::make_unique<CameraOptionsController>(
            mMockICameraSwitchController, *mMockIOptionCamTypeProvider,
            *mCameraOptionsStatusSubscription, mCameraModeContext, mCameraModeContext,
            mCameraModeContext, mCameraModeContext);
        mCameraOptionsController->setViewSynchronizer(mMockIViewSynchronizer);
    }
};

TEST_F(CameraOptionsControllerTest, start_Successful_StartDefaultView)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras()).Times(0);
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::DEFAULT_VIEW));
}

TEST_F(CameraOptionsControllerTest, start_Successful_StartNotDefaultView_OptionCamType_Trailer)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).WillOnce(Return(true));
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_TRAILER}));
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Successful_StartNotDefaultView_OptionCamType_AUX1)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_AUX1}));
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Successful_StartNotDefaultView_OptionCamType_AUX2)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_AUX2}));
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Successful_StartNotDefaultView_OptionCamType_CHMSL)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_CHMSL}));
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Successful_StartNotDefaultView_OptionCamType_NONE)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_NONE}));
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Successful_StartNotDefaultView_WrongOrderedOptionsSize)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{}));
    EXPECT_CALL(*mMockICameraSwitchController,
                setTargetCamera(ECameraTarget::OptionCam2, CameraMode::MANUAL))
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam2,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Failed_SwitchControllerIsNull)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras()).Times(0);
    EXPECT_CALL(*mMockICameraSwitchController, setTargetCamera(_, _)).Times(0);
    mMockICameraSwitchController.reset();
    ASSERT_FALSE(mCameraOptionsController->start(ECameraTarget::OptionCam2,
                                                 ICameraOptionsManager::DEFAULT_VIEW));
}

TEST_F(CameraOptionsControllerTest, start_Failed_RequestViewFailed)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).WillOnce(Return(false));
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_TRAILER}));
    EXPECT_CALL(*mMockICameraSwitchController, setTargetCamera(_, _)).Times(0);
    EXPECT_CALL(*mMockICameraSwitchController, getTargetCamera())
        .WillRepeatedly(Return(ECameraTarget::NONE));
    EXPECT_CALL(
        *mCameraOptionsStatusSubscription,
        sendCameraOptionsStatus(ECameraTarget::OptionCam1, ECameraEvent::ECameraDeactivated));
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, start_Failed_ViewSynchronizerIsNull)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(std::vector<EOptionCamType>{EOptionCamType::OC_TRAILER}));
    EXPECT_CALL(*mMockICameraSwitchController, setTargetCamera(_, _)).Times(0);
    EXPECT_CALL(*mMockICameraSwitchController, getTargetCamera())
        .WillRepeatedly(Return(ECameraTarget::NONE));
    EXPECT_CALL(
        *mCameraOptionsStatusSubscription,
        sendCameraOptionsStatus(ECameraTarget::OptionCam1, ECameraEvent::ECameraDeactivated));
    mMockIViewSynchronizer.reset();
    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1));
}

TEST_F(CameraOptionsControllerTest, stop_Successful)
{
    EXPECT_CALL(*mMockICameraSwitchController, stopCurrentCamera()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraOptionsController->stop());
}

TEST_F(CameraOptionsControllerTest, stop_Failed)
{
    EXPECT_CALL(*mMockICameraSwitchController, stopCurrentCamera()).Times(0);
    mMockICameraSwitchController.reset();
    ASSERT_FALSE(mCameraOptionsController->stop());
}

TEST_P(CameraOptionsControllerTestStart, testStartRejecting)
{
    EXPECT_CALL(*mMockIViewSynchronizer, requestView(_)).Times(0);
    EXPECT_CALL(*mMockIOptionCamTypeProvider, getOrderedOptionCameras()).Times(0);
    EXPECT_CALL(*mMockICameraSwitchController, setTargetCamera(_, _)).Times(0);

    mCameraOptionsController->onIgnStatusChanged(std::get<IS_IGNITION_ON_FLAG>(GetParam()));

    EXPECT_CALL(*mCameraModeContext, isReverseDebDelayActivated())
        .WillRepeatedly(Return(std::get<IS_REVERSE_DEB_DELAY_ACTIVATED_FLAG>(GetParam())));
    EXPECT_CALL(*mCameraModeContext, isAutoModeCompleting())
        .WillRepeatedly(Return(std::get<IS_AUTO_MODE_COMPLETING_FLAG>(GetParam())));
    EXPECT_CALL(*mCameraModeContext, isChatteringCompleting())
        .WillRepeatedly(Return(std::get<IS_CHATTERING_COMPLETING_FLAG>(GetParam())));
    EXPECT_CALL(*mCameraModeContext, isHighSpeedTimerCompleting())
        .WillRepeatedly(Return(std::get<IS_HIGH_SPEED_TIMER_COMPLETING_FLAG>(GetParam())));

    if (std::get<IS_VALID_TARGET_CAMERA_FLAG>(GetParam())) {
        EXPECT_CALL(*mMockICameraSwitchController, getTargetCamera())
            .WillRepeatedly(Return(ECameraTarget::MainCam));
        EXPECT_CALL(
            *mCameraOptionsStatusSubscription,
            sendCameraOptionsStatus(ECameraTarget::OptionCam1, ECameraEvent::ECameraBlocked));
    }
    else {
        EXPECT_CALL(*mMockICameraSwitchController, getTargetCamera())
            .WillRepeatedly(Return(ECameraTarget::NONE));
        EXPECT_CALL(
            *mCameraOptionsStatusSubscription,
            sendCameraOptionsStatus(ECameraTarget::OptionCam1, ECameraEvent::ECameraDeactivated));
    }

    ASSERT_TRUE(mCameraOptionsController->start(ECameraTarget::OptionCam1,
                                                ICameraOptionsManager::DEFAULT_VIEW));
}

INSTANTIATE_TEST_CASE_P(
    CameraOptionsControllerTestStartRejecting,
    CameraOptionsControllerTestStart,
    testing::Values(
        // -Ign, -RevDebDelay, -AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(false, false, false, false, false, false),
        // -Ign, -RevDebDelay, -AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(false, false, false, false, false, true),
        // +Ign, +RevDebDelay, -AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(true, true, false, false, false, false),
        // +Ign, +RevDebDelay, -AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(true, true, false, false, false, true),
        // +Ign, -RevDebDelay, +AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(true, false, true, false, false, false),
        // +Ign, -RevDebDelay, +AutoModeCompl, -ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(true, false, true, false, false, true),
        // +Ign, -RevDebDelay, -AutoModeCompl, +ChattCompl, -HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(true, false, false, true, false, false),
        // +Ign, -RevDebDelay, -AutoModeCompl, +ChattCompl, -HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(true, false, false, true, false, true),
        // +Ign, -RevDebDelay, -AutoModeCompl, -ChattCompl, +HiSpeedTimerCompl, -ValidTgtCamera
        std::make_tuple(true, false, false, false, true, false),
        // +Ign, -RevDebDelay, -AutoModeCompl, -ChattCompl, +HiSpeedTimerCompl, +ValidTgtCamera
        std::make_tuple(true, false, false, false, true, true)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
