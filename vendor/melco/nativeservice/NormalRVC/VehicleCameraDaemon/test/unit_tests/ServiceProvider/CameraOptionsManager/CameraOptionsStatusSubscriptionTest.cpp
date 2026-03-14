/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/CameraOptionsManager/CameraOptionsStatusSubscription.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"

#include "AidlRelated/Mocks/MockICameraOptionsStatusListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraOptionsStatusSubscriptionHelper : public CameraOptionsStatusSubscription {
public:
    CameraOptionsStatusSubscriptionHelper(std::shared_ptr<IDispatcher> dispatcher)
        : CameraOptionsStatusSubscription{dispatcher}
    {
    }

    NotificationWork getNotificationWork()
    {
        return CameraOptionsStatusSubscription::getRegistrationWork();
    }
};

class CameraOptionsStatusSubscriptionTest : public ::testing::Test {
public:
    CameraOptionsStatusSubscriptionTest()
        : mMockCameraOptionsStatusListener{new NiceMock<MockICameraOptionsStatusListener>()}
        , mCameraStatusListener{mMockCameraOptionsStatusListener}
    {
    }

    void SetUp() override
    {
        ASSERT_NE(mDispatcher, nullptr);

        mCameraOptionsStatusSubscription =
            std::make_unique<CameraOptionsStatusSubscription>(mDispatcher);
    }

protected:
    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};

    MockICameraOptionsStatusListener* mMockCameraOptionsStatusListener;
    android::sp<ICameraOptionsStatusListener> mCameraStatusListener;

    std::unique_ptr<CameraOptionsStatusSubscription> mCameraOptionsStatusSubscription;
};

TEST_F(CameraOptionsStatusSubscriptionTest, PassFilterEvent)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_ACTIVATED_MANUALLY,
                                  ICameraOptionsStatusListener::CAMERA_OPTION_SUB1));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraActivated)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_ACTIVATED, _));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraStarted)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_STARTED, _));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraDeactivated)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_DEACTIVATED, _));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraStopped)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_STOPPED, _));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraUnavailable)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_UNAVAILABLE, _));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUnavailable, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraStopChatteringActivated)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(
        *mMockCameraOptionsStatusListener,
        onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_STOP_CHATTERING_ACTIVATED, _));

    mCameraOptionsStatusSubscription->onCameraEvent(InternalCameraEvent(
        ECameraEvent::ECameraStopChatteringActivated, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassECameraEvent_ECameraBedExtenderAvailable)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener,
                onCameraStatusSet(ICameraOptionsStatusListener::CAMERA_BEDEXTENDER, _));

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraBedExtenderAvailable, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassNotOptionCameraTargets)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener, onCameraStatusSet(_, _)).Times(0);

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::NONE));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::MainCam));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::MAX_CAMERAS));
}

TEST_F(CameraOptionsStatusSubscriptionTest, PassNotOptionCameraEvent)
{
    EXPECT_TRUE(mCameraOptionsStatusSubscription->addSubscriber(mCameraStatusListener));

    EXPECT_CALL(*mMockCameraOptionsStatusListener, onCameraStatusSet(_, _)).Times(0);

    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::EDefault, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedEngMode, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraClosed, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraFailed, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(InternalCameraEvent(
        ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::OptionCam1));
    mCameraOptionsStatusSubscription->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::OptionCam1));
}

TEST_F(CameraOptionsStatusSubscriptionTest, getRegistrationWork_NoSubscriber)
{
    CameraOptionsStatusSubscriptionHelper mCameraOptionsStatusSubscriptionHelper{mDispatcher};

    CameraOptionsStatusSubscription::NotificationWork notificationWork =
        mCameraOptionsStatusSubscriptionHelper.getNotificationWork();
    android::IInterface::asBinder(mCameraStatusListener)->resetRemoteBinder();

    EXPECT_CALL(*mMockCameraOptionsStatusListener, onCameraStatusSet(_, _)).Times(0);
    notificationWork(mCameraStatusListener);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
