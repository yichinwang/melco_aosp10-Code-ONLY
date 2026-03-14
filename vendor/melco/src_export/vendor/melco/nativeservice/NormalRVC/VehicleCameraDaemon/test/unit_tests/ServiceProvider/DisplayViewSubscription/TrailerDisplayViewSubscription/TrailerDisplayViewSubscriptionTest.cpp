/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSubscription/TrailerDisplayViewSubscription/TrailerDisplayViewSubscription.h"
#include "AidlRelated/Mocks/MockITrailerViewListener.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcher.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::ByMove;
using testing::Return;

class TrailerDisplayViewSubscriptionTest : public testing::Test {
protected:
    void initializeDispatcher()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void initializeDisplayViewSubscription(std::shared_ptr<MockIDispatcher> dispatcher)
    {
        mTrailerViewSubscription = std::make_unique<TrailerDisplayViewSubscription>(dispatcher);
    }

    void expectWorkingDisplayViewSubscription()
    {
        initializeDispatcher();
        initializeDisplayViewSubscription(mDispatcher);
    }

    android::sp<MockITrailerViewListener> mListener{new MockITrailerViewListener};
    std::shared_ptr<MockIDispatcher> mDispatcher;

    std::unique_ptr<TrailerDisplayViewSubscription> mTrailerViewSubscription;
};

TEST_F(TrailerDisplayViewSubscriptionTest, AddListener_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::NOT_PROGRAMMED,
                                                 ITrailerViewListener::OFF));

    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(TrailerDisplayViewSubscriptionTest, RemoveListener_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));

    EXPECT_TRUE(mTrailerViewSubscription->removeSubscriber(mListener));
}

TEST_F(TrailerDisplayViewSubscriptionTest, NotifyViewChange_Success_Programmed)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::NOT_PROGRAMMED,
                                                 ITrailerViewListener::OFF));
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::PROGRAMMED,
                                                 ITrailerViewListener::VIEW_1));

    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    mTrailerViewSubscription->onTrailerDisplayNotification(data);
    mDispatcher->run();
}

TEST_F(TrailerDisplayViewSubscriptionTest, NotifyViewChange_Success_Not_Programmed)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::NOT_PROGRAMMED,
                                                 ITrailerViewListener::OFF));

    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::NOT_PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::OFF;

    mTrailerViewSubscription->onTrailerDisplayNotification(data);
    mDispatcher->run();
}

TEST_F(TrailerDisplayViewSubscriptionTest, DoubleNotifyViewChange_Success_Programmed)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::NOT_PROGRAMMED,
                                                 ITrailerViewListener::OFF));
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::PROGRAMMED,
                                                 ITrailerViewListener::VIEW_1));

    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();

    TrailerDisplayViewData data;
    data.TrailerInfo = ETrailerInfo::PROGRAMMED;
    data.TrailerDisplayView = ETrailerDisplayView::VIEW_1;

    mTrailerViewSubscription->onTrailerDisplayNotification(data);
    mTrailerViewSubscription->onTrailerDisplayNotification(data);
    mDispatcher->run();
}

TEST_F(TrailerDisplayViewSubscriptionTest, AddListener_BadDispatcher_Fail)
{
    initializeDisplayViewSubscription(nullptr);
    EXPECT_CALL(*mListener, onTrailerViewChanged(_, _)).Times(0);

    EXPECT_FALSE(mTrailerViewSubscription->addSubscriber(mListener));
}

TEST_F(TrailerDisplayViewSubscriptionTest, AddListener_DoubleInvoke_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mListener, onTrailerViewChanged(ITrailerViewListener::NOT_PROGRAMMED,
                                                 ITrailerViewListener::OFF));

    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();

    EXPECT_FALSE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(TrailerDisplayViewSubscriptionTest, RemoveListener_EmptyListeners_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_FALSE(mTrailerViewSubscription->removeSubscriber(mListener));
}

TEST_F(TrailerDisplayViewSubscriptionTest, RemoveListener_DoubleRemove_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_TRUE(mTrailerViewSubscription->addSubscriber(mListener));

    EXPECT_TRUE(mTrailerViewSubscription->removeSubscriber(mListener));
    EXPECT_FALSE(mTrailerViewSubscription->removeSubscriber(mListener));
}

TEST_F(TrailerDisplayViewSubscriptionTest, AddListener_BadListenerHandle_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(0);
    EXPECT_CALL(*mListener, onTrailerViewChanged(_, _)).Times(0);

    android::IInterface::asBinder(mListener)->resetRemoteBinder();
    EXPECT_FALSE(mTrailerViewSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(TrailerDisplayViewSubscriptionTest, RemoveListener_BadListenerHandle_Fail)
{
    expectWorkingDisplayViewSubscription();
    android::IInterface::asBinder(mListener)->resetRemoteBinder();
    EXPECT_FALSE(mTrailerViewSubscription->removeSubscriber(mListener));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
