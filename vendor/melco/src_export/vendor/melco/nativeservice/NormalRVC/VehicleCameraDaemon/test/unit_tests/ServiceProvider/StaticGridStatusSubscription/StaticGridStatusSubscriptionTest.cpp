/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/StaticGridStatusSubscription/StaticGridStatusSubscription.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"

#include "AidlRelated/Mocks/MockIStaticGridStatusListener.h"

#include "Base/Dispatcher/MockIDispatcher.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::ByMove;
using testing::NiceMock;
using testing::Return;

class StaticGridStatusSubscriptionHelper : public StaticGridStatusSubscription {
public:
    StaticGridStatusSubscriptionHelper(std::shared_ptr<IDispatcher> dispatcher)
        : StaticGridStatusSubscription{dispatcher}
    {
    }

    NotificationWork getNotificationWork()
    {
        return StaticGridStatusSubscription::getRegistrationWork();
    }
};

class StaticGridStatusSubscriptionTest : public ::testing::Test {
protected:
    StaticGridStatusSubscriptionTest()
        : mMockIStaticGridStatusListener{new NiceMock<MockIStaticGridStatusListener>()}
        , mStaticGridStatusListener{mMockIStaticGridStatusListener}
    {
    }

    void dispatcherCreation()
    {
        // Dispatcher Creation
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void gridStsSubscriptionCreation()
    {
        mStaticGridStatusSubscription =
            std::make_unique<StaticGridStatusSubscription>(mDispatcher);
    }

    void SetUpFunction()
    {
        dispatcherCreation();
        gridStsSubscriptionCreation();
    }

    std::shared_ptr<MockIDispatcher> mDispatcher;
    std::unique_ptr<StaticGridStatusSubscription> mStaticGridStatusSubscription;
    MockIStaticGridStatusListener* mMockIStaticGridStatusListener;
    android::sp<IStaticGridStatusListener> mStaticGridStatusListener;
};

TEST_F(StaticGridStatusSubscriptionTest, getRegistrationWork_branch)
{
    StaticGridStatusSubscriptionHelper mStaticGridStatusSubscriptionHelper{mDispatcher};

    StaticGridStatusSubscription::NotificationWork notificationWork =
        mStaticGridStatusSubscriptionHelper.getNotificationWork();

    EXPECT_CALL(*mMockIStaticGridStatusListener, onStaticGridStatusUpdate(_));
    notificationWork(mStaticGridStatusListener);

    android::IInterface::asBinder(mStaticGridStatusListener)->resetRemoteBinder();

    EXPECT_CALL(*mMockIStaticGridStatusListener, onStaticGridStatusUpdate(_)).Times(0);
    notificationWork(mStaticGridStatusListener);
}

TEST_F(StaticGridStatusSubscriptionTest, addListener_init_event)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mMockIStaticGridStatusListener, onStaticGridStatusUpdate(_));
    EXPECT_TRUE(mStaticGridStatusSubscription->addSubscriber(mStaticGridStatusListener));
    mDispatcher->run();
}

TEST_F(StaticGridStatusSubscriptionTest, addListener_pass_nullptr)
{
    SetUpFunction();
    EXPECT_FALSE(mStaticGridStatusSubscription->addSubscriber(nullptr));
}

TEST_F(StaticGridStatusSubscriptionTest, removeListener_pass_valid)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_TRUE(mStaticGridStatusSubscription->addSubscriber(mStaticGridStatusListener));
    EXPECT_TRUE(mStaticGridStatusSubscription->removeSubscriber(mStaticGridStatusListener));
    EXPECT_CALL(*mMockIStaticGridStatusListener, onStaticGridStatusUpdate(_)).Times(0);
    mStaticGridStatusSubscription->onStaticGridSts(EStaticGridSts::ON);
    mDispatcher->run();
}

TEST_F(StaticGridStatusSubscriptionTest, removeListener_pass_nullptr)
{
    SetUpFunction();
    EXPECT_FALSE(mStaticGridStatusSubscription->removeSubscriber(nullptr));
}

TEST_F(StaticGridStatusSubscriptionTest, onStaticGridSts_ON)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_TRUE(mStaticGridStatusSubscription->addSubscriber(mStaticGridStatusListener));
    EXPECT_CALL(*mMockIStaticGridStatusListener, onStaticGridStatusUpdate(true));
    mStaticGridStatusSubscription->onStaticGridSts(EStaticGridSts::ON);
    mDispatcher->run();
}

TEST_F(StaticGridStatusSubscriptionTest, onStaticGridSts_OFF)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_TRUE(mStaticGridStatusSubscription->addSubscriber(mStaticGridStatusListener));
    EXPECT_CALL(*mMockIStaticGridStatusListener, onStaticGridStatusUpdate(false));
    mStaticGridStatusSubscription->onStaticGridSts(EStaticGridSts::OFF);
    mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
