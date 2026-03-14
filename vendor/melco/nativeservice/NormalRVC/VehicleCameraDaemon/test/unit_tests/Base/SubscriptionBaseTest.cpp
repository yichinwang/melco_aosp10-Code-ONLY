/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/SubscriptionBase.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"

#include <binder/IInterface.h>
#include <binder/Status.h>
#include <utils/StrongPointer.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

// .:: simple listener implementation to avoid of defining pure virtual methods
class Subscriber : public android::IInterface {
public:
    Subscriber()
        : invoked(false)
    {
    }
    bool invoked;
};

class SubscriptionBaseTestObj : public SubscriptionBase<Subscriber> {
public:
    SubscriptionBaseTestObj(std::shared_ptr<IDispatcher> dispatcher)
        : SubscriptionBase(dispatcher)
    {
    }

    void runNotifySubscribers(NotificationWork func) { notifySubscribers(func); }

    MOCK_METHOD0(getRegistrationWork, NotificationWork(void));
};

TEST(SubscriptionBaseTest, LambdaPresenceBranchTest)
{
    MockIDispatcherFactory dispatcherFactory;
    EXPECT_CALL(dispatcherFactory, createDispatcher())
        .WillOnce(testing::Return(testing::ByMove(std::make_unique<MockDelayIDispatcher>())));
    SubscriptionBaseTestObj subscription(dispatcherFactory.createDispatcher());
    auto func = [](::android::sp<Subscriber>& listener) { listener->invoked = true; };

    android::sp<Subscriber> subscriber{new Subscriber()};
    EXPECT_CALL(subscription, getRegistrationWork()).WillOnce(testing::Return(func));
    subscription.addSubscriber(subscriber);
    ASSERT_TRUE(subscriber->invoked);

    // .:: notify with empty func
    subscriber->invoked = false;
    subscription.runNotifySubscribers(nullptr);

    // .:: notify with valid lambda
    subscription.runNotifySubscribers(func);
    ASSERT_TRUE(subscriber->invoked);
}
