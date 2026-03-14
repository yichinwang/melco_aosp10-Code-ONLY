/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/GearEngagedStatusSubscription/GearEngagedStatusSubscription.h"
#include "AidlRelated/Mocks/MockIGearEngagedStatusListenerExt.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcher.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::NiceMock;

class GearEngagedStatusSubscriptionHelper : public GearEngagedStatusSubscription {
public:
    GearEngagedStatusSubscriptionHelper(std::shared_ptr<IDispatcher> dispatcher)
        : GearEngagedStatusSubscription{dispatcher}
    {
    }

    SubscriptionBase<IGearEngagedStatusListenerExt>::NotificationWork getNotificationWork()
    {
        return GearEngagedStatusSubscription::getRegistrationWork();
    }
};

class GearEngagedStatusSubscriptionTest : public ::testing::Test {
protected:
    GearEngagedStatusSubscriptionTest()
        : mMockIGearEngagedStatusListener{new NiceMock<MockIGearEngagedStatusListenerExt>()}
        , mGearEngagedStatusListener{mMockIGearEngagedStatusListener}
    {
    }

    void dispatcherCreation()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void SetUpFunction()
    {
        dispatcherCreation();
        mGearEngagedStatusSubscription =
            std::make_unique<GearEngagedStatusSubscription>(mDispatcher);
    }

    std::shared_ptr<MockIDispatcher> mDispatcher;
    std::unique_ptr<GearEngagedStatusSubscription> mGearEngagedStatusSubscription;
    MockIGearEngagedStatusListenerExt* mMockIGearEngagedStatusListener;
    android::sp<IGearEngagedStatusListenerExt> mGearEngagedStatusListener;
};

TEST_F(GearEngagedStatusSubscriptionTest, getRegistrationWork_branch)
{
    GearEngagedStatusSubscriptionHelper mGearEngagedStatusSubscriptionHelper{mDispatcher};

    GearEngagedStatusSubscription::NotificationWork notificationWork =
        mGearEngagedStatusSubscriptionHelper.getNotificationWork();

    EXPECT_CALL(*mMockIGearEngagedStatusListener, onGearEngagedStatusChanged(_));
    notificationWork(mGearEngagedStatusListener);

    android::IInterface::asBinder(mGearEngagedStatusListener)->resetRemoteBinder();

    EXPECT_CALL(*mMockIGearEngagedStatusListener, onGearEngagedStatusChanged(_)).Times(0);
    notificationWork(mGearEngagedStatusListener);
}

TEST_F(GearEngagedStatusSubscriptionTest, addListener_init_event)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mMockIGearEngagedStatusListener, onGearEngagedStatusChanged(_));
    EXPECT_TRUE(mGearEngagedStatusSubscription->addSubscriber(mGearEngagedStatusListener));
    mDispatcher->run();
}

TEST_F(GearEngagedStatusSubscriptionTest, addListener_pass_nullptr)
{
    SetUpFunction();
    EXPECT_FALSE(mGearEngagedStatusSubscription->addSubscriber(nullptr));
}

TEST_F(GearEngagedStatusSubscriptionTest, removeListener_pass_valid)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_TRUE(mGearEngagedStatusSubscription->addSubscriber(mGearEngagedStatusListener));
    EXPECT_TRUE(mGearEngagedStatusSubscription->removeSubscriber(mGearEngagedStatusListener));
    EXPECT_CALL(*mMockIGearEngagedStatusListener, onGearEngagedStatusChanged(_)).Times(0);
    mGearEngagedStatusSubscription->onGearEngagedStatusChanged(EGearEngagedForDisplayStatus::N);
    mDispatcher->run();
}

TEST_F(GearEngagedStatusSubscriptionTest, removeListener_pass_nullptr)
{
    SetUpFunction();
    EXPECT_FALSE(mGearEngagedStatusSubscription->removeSubscriber(nullptr));
}

TEST_F(GearEngagedStatusSubscriptionTest, onGearEngagedStatusChanged_send_existed_status)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_TRUE(mGearEngagedStatusSubscription->addSubscriber(mGearEngagedStatusListener));
    EXPECT_CALL(*mMockIGearEngagedStatusListener, onGearEngagedStatusChanged(_));
    mGearEngagedStatusSubscription->onGearEngagedStatusChanged(EGearEngagedForDisplayStatus::R);
    mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
