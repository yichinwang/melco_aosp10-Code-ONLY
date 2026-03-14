/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HatchStatus/HatchStatusSubscription.h"
#include "AidlRelated/Mocks/MockIHatchStatusListener.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"

#include <cstdlib>
#include <ctime>
#include <vector>

#include <gtest/gtest.h>
#include <utils/StrongPointer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HatchStatusSubscriptionTest : public ::testing::Test {
protected:
    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};
    std::vector<android::sp<MockIHatchStatusListener>> mValidListeners;

    void SetUp() override
    {
        srand(time(NULL));
        for (int i = 0; i < rand() % 30 + 1; i++) {
            android::sp<MockIHatchStatusListener> listener = new MockIHatchStatusListener();
            android::IInterface::asBinder(listener)->remoteBinder()->setHandle(i);
            mValidListeners.push_back(listener);
        }
    }
};

TEST_F(HatchStatusSubscriptionTest, onHatchStatusChanged)
{
    HatchStatusSubscription hatchStatusSubscription(mDispatcher);

    for (auto& listener : mValidListeners)
        EXPECT_TRUE(hatchStatusSubscription.addSubscriber(listener));

    for (auto& listener : mValidListeners)
        EXPECT_CALL(*listener, onHatchStatusChanged(true)).Times(1);
    hatchStatusSubscription.onHatchStatusChanged(true);

    for (auto& listener : mValidListeners)
        EXPECT_CALL(*listener, onHatchStatusChanged(false)).Times(1);
    hatchStatusSubscription.onHatchStatusChanged(false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
