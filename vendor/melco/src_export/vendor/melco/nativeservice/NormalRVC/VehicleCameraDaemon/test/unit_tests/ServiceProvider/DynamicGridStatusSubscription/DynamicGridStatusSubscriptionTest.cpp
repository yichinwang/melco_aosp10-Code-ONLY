/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DynamicGridStatusSubscription/DynamicGridStatusSubscription.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"

#include "AidlRelated/Mocks/MockIDynamicGridStatusListener.h"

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

class DynamicGridStatusSubscriptionHelper : public DynamicGridStatusSubscription {
public:
    DynamicGridStatusSubscriptionHelper(std::shared_ptr<IDispatcher> dispatcher)
        : DynamicGridStatusSubscription{dispatcher}
    {
    }

    NotificationWork getNotificationWork()
    {
        return DynamicGridStatusSubscription::getRegistrationWork();
    }
};

class DynamicGridStatusSubscriptionTest : public ::testing::Test {
protected:
    DynamicGridStatusSubscriptionTest()
        : mMockIDynamicGridStatusListener{new NiceMock<MockIDynamicGridStatusListener>()}
        , mDynamicGridStatusListener{mMockIDynamicGridStatusListener}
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
        mDynamicGridStatusSubscription =
            std::make_unique<DynamicGridStatusSubscription>(mDispatcher);
    }

    void SetUpFunction()
    {
        dispatcherCreation();
        gridStsSubscriptionCreation();
    }

    std::shared_ptr<MockIDispatcher> mDispatcher;
    std::unique_ptr<DynamicGridStatusSubscription> mDynamicGridStatusSubscription;
    MockIDynamicGridStatusListener* mMockIDynamicGridStatusListener;
    android::sp<IDynamicGridStatusListener> mDynamicGridStatusListener;
};

TEST_F(DynamicGridStatusSubscriptionTest, getRegistrationWork_branch)
{
    DynamicGridStatusSubscriptionHelper mDynamicGridStatusSubscriptionHelper{mDispatcher};

    DynamicGridStatusSubscription::NotificationWork notificationWork =
        mDynamicGridStatusSubscriptionHelper.getNotificationWork();

    EXPECT_CALL(*mMockIDynamicGridStatusListener, onDynamicGridStatusUpdate(_));
    notificationWork(mDynamicGridStatusListener);

    android::IInterface::asBinder(mDynamicGridStatusListener)->resetRemoteBinder();

    EXPECT_CALL(*mMockIDynamicGridStatusListener, onDynamicGridStatusUpdate(_)).Times(0);
    notificationWork(mDynamicGridStatusListener);
}

TEST_F(DynamicGridStatusSubscriptionTest, addListener_init_event)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mMockIDynamicGridStatusListener, onDynamicGridStatusUpdate(_));
    EXPECT_TRUE(mDynamicGridStatusSubscription->addSubscriber(mDynamicGridStatusListener));
    mDispatcher->run();
}

TEST_F(DynamicGridStatusSubscriptionTest, addListener_pass_nullptr)
{
    SetUpFunction();
    EXPECT_FALSE(mDynamicGridStatusSubscription->addSubscriber(nullptr));
}

TEST_F(DynamicGridStatusSubscriptionTest, removeListener_pass_valid)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_TRUE(mDynamicGridStatusSubscription->addSubscriber(mDynamicGridStatusListener));
    EXPECT_TRUE(mDynamicGridStatusSubscription->removeSubscriber(mDynamicGridStatusListener));
    EXPECT_CALL(*mMockIDynamicGridStatusListener, onDynamicGridStatusUpdate(_)).Times(0);
    mDynamicGridStatusSubscription->onDynamicGridSts(EDynamicGridSts::ON);
    mDispatcher->run();
}

TEST_F(DynamicGridStatusSubscriptionTest, removeListener_pass_nullptr)
{
    SetUpFunction();
    EXPECT_FALSE(mDynamicGridStatusSubscription->removeSubscriber(nullptr));
}

TEST_F(DynamicGridStatusSubscriptionTest, onDynamicGridSts_ON)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_TRUE(mDynamicGridStatusSubscription->addSubscriber(mDynamicGridStatusListener));
    EXPECT_CALL(*mMockIDynamicGridStatusListener, onDynamicGridStatusUpdate(true));
    mDynamicGridStatusSubscription->onDynamicGridSts(EDynamicGridSts::ON);
    mDispatcher->run();
}

TEST_F(DynamicGridStatusSubscriptionTest, onDynamicGridSts_OFF)
{
    SetUpFunction();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_TRUE(mDynamicGridStatusSubscription->addSubscriber(mDynamicGridStatusListener));
    EXPECT_CALL(*mMockIDynamicGridStatusListener, onDynamicGridStatusUpdate(false));
    mDynamicGridStatusSubscription->onDynamicGridSts(EDynamicGridSts::OFF);
    mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
