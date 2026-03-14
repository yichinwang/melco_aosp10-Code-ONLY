/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/CameraStatusSubscription/CameraStatusSubscription.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "ConfigProvider/MockICameraTypeProvider.h"

#include "AidlRelated/Mocks/MockICameraStatusListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraStatusSubscriptionHelper : public CameraStatusSubscription {
public:
    CameraStatusSubscriptionHelper(std::shared_ptr<IDispatcher> dispatcher,
                                   MockICameraTypeProvider& cameraTypeProvider)
        : CameraStatusSubscription{dispatcher, cameraTypeProvider}
    {
    }

    NotificationWork getNotificationWork()
    {
        return CameraStatusSubscription::getRegistrationWork();
    }
};

class CameraStatusSubscriptionTest : public ::testing::Test {
protected:
    CameraStatusSubscriptionTest()
        : mMockCameraStatusListener{new NiceMock<MockICameraStatusListener>()}
        , mCameraStatusListener{mMockCameraStatusListener}
    {
    }
    void SetUp() override
    {
        ASSERT_TRUE(mDispatcher);
        ON_CALL(mCameraTypeProvider, getCameraType()).WillByDefault(Return(CamType::CT_ARVC));

        mCameraStatusSubscription =
            std::make_unique<CameraStatusSubscription>(mDispatcher, mCameraTypeProvider);
    }

    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};
    NiceMock<MockICameraTypeProvider> mCameraTypeProvider;
    std::unique_ptr<CameraStatusSubscription> mCameraStatusSubscription;
    MockICameraStatusListener* mMockCameraStatusListener;
    android::sp<ICameraStatusListener> mCameraStatusListener;
};

TEST_F(CameraStatusSubscriptionTest, getRegistrationWork_branch)
{
    CameraStatusSubscriptionHelper mCameraStatusSubscriptionHelper{mDispatcher,
                                                                   mCameraTypeProvider};

    CameraStatusSubscription::NotificationWork notificationWork =
        mCameraStatusSubscriptionHelper.getNotificationWork();

    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_));
    notificationWork(mCameraStatusListener);

    android::IInterface::asBinder(mCameraStatusListener)->resetRemoteBinder();

    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_)).Times(0);
    notificationWork(mCameraStatusListener);
}

TEST_F(CameraStatusSubscriptionTest, addListener_init_event)
{
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_DEFAULT));
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
}

TEST_F(CameraStatusSubscriptionTest, addListener_pass_nullptr)
{
    EXPECT_FALSE(mCameraStatusSubscription->addSubscriber(nullptr));
}

TEST_F(CameraStatusSubscriptionTest, removeListener_pass_valid)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_TRUE(mCameraStatusSubscription->removeSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_)).Times(0);
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, removeListener_pass_nullptr)
{
    EXPECT_FALSE(mCameraStatusSubscription->removeSubscriber(nullptr));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraActivated)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_ACTIVATED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraActivatedManually)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_ACTIVATED_MANUALLY));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraStarted)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_STARTED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraDeactivated)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_STARTED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_DEACTIVATED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraStopped)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_STARTED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_STOPPED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraUnavailable)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_UNAVAILABLE));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUnavailable, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraStopChatteringActivated)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));

    mCameraStatusSubscription->onRoleChanged();
    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_not_pass_CameraStopChatteringActivated)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraStatusListener,
                onCameraStatusSet(ICameraStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED))
        .Times(0);
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_another_valid_value)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_)).Times(0);
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::EDefault, ECameraTarget::MainCam));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraClosed, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, onCameraEvent_pass_CameraFailed)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_));
    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraFailed, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, getRegistrationWork_CamType_NoCam)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));
    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_)).Times(0);

    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraBedExtenderAvailable, ECameraTarget::MainCam));
}

TEST_F(CameraStatusSubscriptionTest, getRegistrationWork_Failed_CamTypeIsNotMainCam)
{
    EXPECT_TRUE(mCameraStatusSubscription->addSubscriber(mCameraStatusListener));
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(0);
    EXPECT_CALL(*mMockCameraStatusListener, onCameraStatusSet(_)).Times(0);

    mCameraStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraBedExtenderAvailable, ECameraTarget::NONE));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
