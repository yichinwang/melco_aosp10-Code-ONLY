/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "src/ServiceProvider/TrgLockOutPopUpSubscription/TrgLockOutPopUpSubscription.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"

#include "test/stubs/external/AidlRelated/Mocks/MockITrgLockOutPopUpListener.h"

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const int TRG_MAX_SPEED{130};
}
class TrgLockOutPopUpSubscriptionTest : public ::testing::Test {
public:
    bool mShowTrgPopUpLockOut{false};
    SpeedData mSpeedData{TRG_MAX_SPEED - 1, 110};
    CameraDisplayViewData mCameraDisplayView{EDisplayView::OFF};

protected:
    TrgLockOutPopUpSubscriptionTest()
        : mMockTrgLockOutPopUpListener{new NiceMock<MockITrgLockOutPopUpListener>()}
        , mTrgLockOutPopUpListener{mMockTrgLockOutPopUpListener}
    {
    }

    void SetUp() override
    {
        ASSERT_TRUE(mDispatcher);

        mTrgLockOutPopUpSubscription = std::make_unique<TrgLockOutPopUpSubscription>(mDispatcher);
    }

    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};
    std::unique_ptr<TrgLockOutPopUpSubscription> mTrgLockOutPopUpSubscription;
    MockITrgLockOutPopUpListener* mMockTrgLockOutPopUpListener;
    android::sp<ITrgLockOutPopUpListener> mTrgLockOutPopUpListener;
};

TEST_F(TrgLockOutPopUpSubscriptionTest, getRegistrationWork_branch)
{
    TrgLockOutPopUpSubscription trgLockOutPopUpSubscription{mDispatcher};
    TrgLockOutPopUpSubscription::NotificationWork notificationWork =
        trgLockOutPopUpSubscription.getRegistrationWork();

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(_));
    notificationWork(mTrgLockOutPopUpListener);

    android::IInterface::asBinder(mTrgLockOutPopUpListener)->resetRemoteBinder();

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(_)).Times(0);
    notificationWork(mTrgLockOutPopUpListener);
}

TEST_F(TrgLockOutPopUpSubscriptionTest, addListener_init_event)
{
    mShowTrgPopUpLockOut = false;
    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut));
    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));
}

TEST_F(TrgLockOutPopUpSubscriptionTest, addListener_pass_nullptr)
{
    EXPECT_FALSE(mTrgLockOutPopUpSubscription->addSubscriber(nullptr));
}

TEST_F(TrgLockOutPopUpSubscriptionTest, removeListener_pass_valid)
{
    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_7;
    mCameraDisplayView.CameraImageMoreCamsSts = EImageMoreCamsSts::NOT_PRESSED;
    mSpeedData.vehicleSpeed = TRG_MAX_SPEED;
    mShowTrgPopUpLockOut = false;

    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));
    EXPECT_TRUE(mTrgLockOutPopUpSubscription->removeSubscriber(mTrgLockOutPopUpListener));
    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(_)).Times(0);

    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
}

TEST_F(TrgLockOutPopUpSubscriptionTest, removeListener_pass_nullptr)
{
    EXPECT_FALSE(mTrgLockOutPopUpSubscription->removeSubscriber(nullptr));
}

TEST_F(TrgLockOutPopUpSubscriptionTest, onSpeed_less_then_MaxSpeed)
{
    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_7;
    mCameraDisplayView.CameraImageMoreCamsSts = EImageMoreCamsSts::NOT_PRESSED;
    mSpeedData.vehicleSpeed = TRG_MAX_SPEED - 1;
    mShowTrgPopUpLockOut = false;

    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));
    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(0);

    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
}

TEST_F(TrgLockOutPopUpSubscriptionTest, CameraDisplayView_is_unsuitable)
{
    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_6;
    mCameraDisplayView.CameraImageMoreCamsSts = EImageMoreCamsSts::NOT_PRESSED;
    mSpeedData.vehicleSpeed = TRG_MAX_SPEED;
    mShowTrgPopUpLockOut = false;

    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));
    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(0);

    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
}

TEST_F(TrgLockOutPopUpSubscriptionTest, all_conditions_met)
{
    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));

    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_7;
    mCameraDisplayView.CameraImageMoreCamsSts = EImageMoreCamsSts::NOT_PRESSED;
    mSpeedData.vehicleSpeed = TRG_MAX_SPEED;
    mShowTrgPopUpLockOut = true;

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(1);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);
}

TEST_F(TrgLockOutPopUpSubscriptionTest, speedChangedToLessMaxSpeed)
{
    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));

    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_7;
    mCameraDisplayView.CameraImageMoreCamsSts = EImageMoreCamsSts::NOT_PRESSED;
    mSpeedData.vehicleSpeed = TRG_MAX_SPEED;
    mShowTrgPopUpLockOut = true;

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(1);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);

    mSpeedData.vehicleSpeed = TRG_MAX_SPEED - 1;
    mShowTrgPopUpLockOut = false;

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(1);
    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);
}

TEST_F(TrgLockOutPopUpSubscriptionTest, displayCameraViewChangedToUnsuitable)
{
    EXPECT_TRUE(mTrgLockOutPopUpSubscription->addSubscriber(mTrgLockOutPopUpListener));

    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_7;
    mCameraDisplayView.CameraImageMoreCamsSts = EImageMoreCamsSts::NOT_PRESSED;
    mSpeedData.vehicleSpeed = TRG_MAX_SPEED;
    mShowTrgPopUpLockOut = true;

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(1);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
    mTrgLockOutPopUpSubscription->onSpeed(mSpeedData);

    mCameraDisplayView.CameraDisplayView = EDisplayView::VIEW_6;
    mShowTrgPopUpLockOut = false;

    EXPECT_CALL(*mMockTrgLockOutPopUpListener, onTrgLockOutPopUpStatusChange(mShowTrgPopUpLockOut))
        .Times(1);
    mTrgLockOutPopUpSubscription->onCameraDisplayNotification(mCameraDisplayView);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com