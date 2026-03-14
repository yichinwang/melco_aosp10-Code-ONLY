/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/DisplayViewSubscription/CameraDisplayViewSubscription/CameraDisplayViewSubscription.h"
#include "AidlRelated/Mocks/MockIDisplayViewListener.h"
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

class CameraDisplayViewSubscriptionTest : public testing::Test {
protected:
    void initializeDispatcher()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void initializeDisplayViewSubscription(std::shared_ptr<MockIDispatcher> dispatcher)
    {
        mDisplayViewSubscription = std::make_unique<CameraDisplayViewSubscription>(dispatcher);
    }

    void expectWorkingDisplayViewSubscription()
    {
        initializeDispatcher();
        initializeDisplayViewSubscription(mDispatcher);
    }

    android::sp<MockIDisplayViewListener> mListener{new MockIDisplayViewListener};
    std::shared_ptr<MockIDispatcher> mDispatcher;

    std::unique_ptr<CameraDisplayViewSubscription> mDisplayViewSubscription;
};

TEST_F(CameraDisplayViewSubscriptionTest, AddListener_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mListener, onDisplayViewChanged(IDisplayViewListener::OFF));

    EXPECT_TRUE(mDisplayViewSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(CameraDisplayViewSubscriptionTest, RemoveListener_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_TRUE(mDisplayViewSubscription->addSubscriber(mListener));

    EXPECT_TRUE(mDisplayViewSubscription->removeSubscriber(mListener));
}

TEST_F(CameraDisplayViewSubscriptionTest, NotifyViewChange_Success)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(2);
    EXPECT_CALL(*mListener, onDisplayViewChanged(IDisplayViewListener::OFF));
    EXPECT_CALL(*mListener, onDisplayViewChanged(IDisplayViewListener::VIEW_1));

    EXPECT_TRUE(mDisplayViewSubscription->addSubscriber(mListener));
    mDispatcher->run();

    CameraDisplayViewData data;
    data.CameraDisplayView = EDisplayView::VIEW_1;

    mDisplayViewSubscription->onCameraDisplayNotification(data);
    mDispatcher->run();
}

TEST_F(CameraDisplayViewSubscriptionTest, AddListener_BadDispatcher_Fail)
{
    initializeDisplayViewSubscription(nullptr);
    EXPECT_CALL(*mListener, onDisplayViewChanged(_)).Times(0);

    EXPECT_FALSE(mDisplayViewSubscription->addSubscriber(mListener));
}

TEST_F(CameraDisplayViewSubscriptionTest, AddListener_DoubleInvoke_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_CALL(*mListener, onDisplayViewChanged(IDisplayViewListener::OFF));

    EXPECT_TRUE(mDisplayViewSubscription->addSubscriber(mListener));
    mDispatcher->run();

    EXPECT_FALSE(mDisplayViewSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(CameraDisplayViewSubscriptionTest, RemoveListener_EmptyListeners_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_FALSE(mDisplayViewSubscription->removeSubscriber(mListener));
}

TEST_F(CameraDisplayViewSubscriptionTest, RemoveListener_DoubleRemove_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(1);
    EXPECT_TRUE(mDisplayViewSubscription->addSubscriber(mListener));

    EXPECT_TRUE(mDisplayViewSubscription->removeSubscriber(mListener));
    EXPECT_FALSE(mDisplayViewSubscription->removeSubscriber(mListener));
}

TEST_F(CameraDisplayViewSubscriptionTest, AddListener_BadListenerHandle_Fail)
{
    expectWorkingDisplayViewSubscription();
    EXPECT_CALL(*mDispatcher, RunAsync(_, _)).Times(0);
    EXPECT_CALL(*mListener, onDisplayViewChanged(_)).Times(0);

    android::IInterface::asBinder(mListener)->resetRemoteBinder();
    EXPECT_FALSE(mDisplayViewSubscription->addSubscriber(mListener));
    mDispatcher->run();
}

TEST_F(CameraDisplayViewSubscriptionTest, RemoveListener_BadListenerHandle_Fail)
{
    expectWorkingDisplayViewSubscription();
    android::IInterface::asBinder(mListener)->resetRemoteBinder();
    EXPECT_FALSE(mDisplayViewSubscription->removeSubscriber(mListener));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
