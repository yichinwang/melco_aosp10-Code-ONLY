/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchEvents/OptionalCameraButtonPressSubscription/OptionalCameraButtonPressSubscription.h"
#include "AidlRelated/Mocks/MockIOptionalCameraButtonPressListener.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "CpuComInteraction/DisplayView/Data/CameraViewData/CameraDisplayViewData.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::ByMove;
using testing::Return;

class OptionalCameraButtonPressSubscriptionTest : public testing::Test {
protected:
    void initializeDispatcher()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void initializeDisplayViewSubscription(std::shared_ptr<MockIDispatcher> dispatcher)
    {
        mOptionalCameraButtonPressSubscription =
            std::make_unique<OptionalCameraButtonPressSubscription>(dispatcher,
                                                                    mMockIOptionCamTypeProvider);
    }

    void expectWorkingDisplayViewSubscription()
    {
        initializeDispatcher();
        initializeDisplayViewSubscription(mDispatcher);
    }

    android::sp<MockIOptionalCameraButtonPressListener> mListener{
        new MockIOptionalCameraButtonPressListener};
    std::shared_ptr<MockIDispatcher> mDispatcher;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;

    std::unique_ptr<OptionalCameraButtonPressSubscription> mOptionalCameraButtonPressSubscription;
};

TEST_F(OptionalCameraButtonPressSubscriptionTest, AddListener_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras());

    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_NOT_PRESSED));

    EXPECT_TRUE(mOptionalCameraButtonPressSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(OptionalCameraButtonPressSubscriptionTest, RemoveListener_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(
            std::vector<EOptionCamType>{EOptionCamType::OC_TRAILER, EOptionCamType::OC_AUX2}));

    EXPECT_TRUE(mOptionalCameraButtonPressSubscription->addSubscriber(mListener));

    EXPECT_TRUE(mOptionalCameraButtonPressSubscription->removeSubscriber(mListener));
}

TEST_F(OptionalCameraButtonPressSubscriptionTest,
       NotifyCameraAuxCamStsPressed_TrailerCamConnected_NotifyAUX2Pressed)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(Return(
            std::vector<EOptionCamType>{EOptionCamType::OC_AUX1, EOptionCamType::OC_TRAILER}));
    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_NOT_PRESSED));
    EXPECT_TRUE(mOptionalCameraButtonPressSubscription->addSubscriber(mListener));
    mDispatcher->run();

    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_AUX2));
    CameraDisplayViewData cameraDisplayData;
    cameraDisplayData.CameraAuxCamSts = EAuxCamSts::PRESSED;

    mOptionalCameraButtonPressSubscription->onCameraDisplayNotification(cameraDisplayData);
    mDispatcher->run();
}

TEST_F(OptionalCameraButtonPressSubscriptionTest,
       NotifyCameraAuxCamStsPressed_TrailerCamIsNotConnected_NotifyAUX1Pressed)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(
            Return(std::vector<EOptionCamType>{EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}));
    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_NOT_PRESSED));
    EXPECT_TRUE(mOptionalCameraButtonPressSubscription->addSubscriber(mListener));
    mDispatcher->run();

    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_AUX1));

    CameraDisplayViewData cameraDisplayData;
    cameraDisplayData.CameraAuxCamSts = EAuxCamSts::PRESSED;

    mOptionalCameraButtonPressSubscription->onCameraDisplayNotification(cameraDisplayData);
    mDispatcher->run();
}

TEST_F(OptionalCameraButtonPressSubscriptionTest,
       NotifyCameraAuxCamStsPressed_InvalidCameraTarget_NotifyAUX1Pressed)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
        .WillRepeatedly(
            Return(std::vector<EOptionCamType>{EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2}));
    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_NOT_PRESSED));
    EXPECT_TRUE(mOptionalCameraButtonPressSubscription->addSubscriber(mListener));
    mDispatcher->run();

    EXPECT_CALL(*mListener, onOptionalCameraButtonPressed(
                                IOptionalCameraButtonPressListener::CAMERA_BUTTON_AUX1));

    CameraDisplayViewData cameraDisplayData;
    cameraDisplayData.CameraAuxCamSts = EAuxCamSts::PRESSED;

    mOptionalCameraButtonPressSubscription->onCameraDisplayNotification(cameraDisplayData);
    mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
