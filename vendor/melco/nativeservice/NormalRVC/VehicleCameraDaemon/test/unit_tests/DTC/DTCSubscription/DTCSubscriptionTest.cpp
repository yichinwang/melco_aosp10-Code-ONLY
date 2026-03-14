/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/DTCSubscription/DTCSubscription.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "DTC/VideoInputChecker/MockIVideoInputChecker.h"
#include <AidlRelated/Mocks/MockIDTCListener.h>

#include <cstdlib>
#include <ctime>
#include <memory>
#include <vector>

#include <gtest/gtest.h>

#include <utils/StrongPointer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::InSequence;
using ::testing::NiceMock;
using ::testing::Return;

class DTCSubscriptionTest : public ::testing::Test {
protected:
    MockIDispatcherFactory mDispatcherFactory;
    MockICameraTypeProvider mCameraTypeProvider;

    std::unique_ptr<DTCSubscription> mDTCSubscription;

    std::vector<android::sp<MockIDTCListener>> mValidListeners;

    void SetUp() override
    {
        srand(time(NULL));
        for (int i = 0; i < rand() % 30 + 1; i++) {
            android::sp<MockIDTCListener> listener{new NiceMock<MockIDTCListener>()};
            android::IInterface::asBinder(listener)->remoteBinder()->setHandle(i);
            mValidListeners.push_back(listener);
        }
        EXPECT_CALL(mDispatcherFactory, createDispatcher())
            .WillOnce(Return(testing::ByMove(std::make_unique<MockDelayIDispatcher>())));
        ON_CALL(mCameraTypeProvider, getCameraType()).WillByDefault(Return(CamType::CT_ARVC));

        mDTCSubscription = std::make_unique<DTCSubscription>(mDispatcherFactory.createDispatcher(),
                                                             mCameraTypeProvider);
    }
};

TEST_F(DTCSubscriptionTest, addListener)
{
    for (auto& listener : mValidListeners)
        EXPECT_TRUE(mDTCSubscription->addSubscriber(listener));
    for (auto& listener : mValidListeners)
        EXPECT_CALL(*listener, onVideoInputStatusChanged(true)).Times(1);
    mDTCSubscription->onVideoInputStatusChanged(true);
}

TEST_F(DTCSubscriptionTest, addListener_listenerAlreadyExists)
{
    android::sp<MockIDTCListener> listener{new MockIDTCListener()};
    EXPECT_TRUE(mDTCSubscription->addSubscriber(listener));
    EXPECT_FALSE(mDTCSubscription->addSubscriber(listener));
    EXPECT_CALL(*listener, onVideoInputStatusChanged(true)).Times(1);
    mDTCSubscription->onVideoInputStatusChanged(true);
}

TEST_F(DTCSubscriptionTest, addListener_remoteBinderIsNull)
{
    android::sp<MockIDTCListener> listener{new MockIDTCListener()};
    android::IInterface::asBinder(listener)->resetRemoteBinder();
    EXPECT_FALSE(mDTCSubscription->addSubscriber(listener));
    EXPECT_CALL(*listener, onVideoInputStatusChanged(_)).Times(0);
    mDTCSubscription->onVideoInputStatusChanged(true);
}

TEST_F(DTCSubscriptionTest, addListener_removeListener_nullListener)
{
    android::sp<MockIDTCListener> listener{nullptr};
    EXPECT_FALSE(mDTCSubscription->addSubscriber(listener));
    EXPECT_FALSE(mDTCSubscription->removeSubscriber(listener));
}

TEST_F(DTCSubscriptionTest, removeListener)
{
    // Make sure all the listeners were successfully added:
    for (auto& listener : mValidListeners)
        EXPECT_TRUE(mDTCSubscription->addSubscriber(listener));
    // Remove all the listeners:
    for (auto& listener : mValidListeners)
        EXPECT_TRUE(mDTCSubscription->removeSubscriber(listener));
    for (auto& listener : mValidListeners)
        EXPECT_CALL(*listener, onVideoInputStatusChanged(_)).Times(0);
    mDTCSubscription->onVideoInputStatusChanged(false);
}

TEST_F(DTCSubscriptionTest, removeListener_remoteBinderIsNull)
{
    android::sp<MockIDTCListener> listener{new MockIDTCListener()};
    EXPECT_TRUE(mDTCSubscription->addSubscriber(listener));
    android::IInterface::asBinder(listener)->resetRemoteBinder();
    EXPECT_FALSE(mDTCSubscription->removeSubscriber(listener));
    EXPECT_CALL(*listener, onVideoInputStatusChanged(false)).Times(0);
    mDTCSubscription->onVideoInputStatusChanged(false);
}

TEST_F(DTCSubscriptionTest, removeListener_emptyContainer)
{
    android::sp<MockIDTCListener> listener{new MockIDTCListener()};
    EXPECT_FALSE(mDTCSubscription->removeSubscriber(listener));
    EXPECT_CALL(*listener, onVideoInputStatusChanged(_)).Times(0);
    mDTCSubscription->onVideoInputStatusChanged(false);
}

TEST_F(DTCSubscriptionTest, removeListener_noSuchListener)
{
    InSequence seq;
    android::sp<MockIDTCListener> listenerOne{new MockIDTCListener()};
    android::IInterface::asBinder(listenerOne)->remoteBinder()->setHandle(1);
    android::sp<MockIDTCListener> listenerTwo{new MockIDTCListener()};
    android::IInterface::asBinder(listenerTwo)->remoteBinder()->setHandle(2);
    EXPECT_TRUE(mDTCSubscription->addSubscriber(listenerTwo));
    EXPECT_FALSE(mDTCSubscription->removeSubscriber(listenerOne));
    EXPECT_CALL(*listenerOne, onVideoInputStatusChanged(_)).Times(0);
    EXPECT_CALL(*listenerTwo, onVideoInputStatusChanged(_)).Times(1);
    mDTCSubscription->onVideoInputStatusChanged(false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
