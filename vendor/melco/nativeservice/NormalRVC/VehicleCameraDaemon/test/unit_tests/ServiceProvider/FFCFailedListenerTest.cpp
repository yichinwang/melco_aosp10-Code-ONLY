/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "src/ServiceProvider/FFCFailedListener.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;

class FFCFailedListenerTest : public ::testing::Test {
public:
    FFCFailedListenerTest()
        : mMockIEventQueuePusher{new MockIEventQueuePusher<ECameraEvent>}
        , mFFCFailedListener{new FFCFailedListener(mMockIEventQueuePusher)}
    {
    }

protected:
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mMockIEventQueuePusher;

    std::unique_ptr<IFFCFailedListener> mFFCFailedListener;
};

TEST_F(FFCFailedListenerTest, PassValidEventAdapter)
{
    EXPECT_CALL(*mMockIEventQueuePusher, putEvent(ECameraEvent::ECameraFailed)).Times(1);
    mFFCFailedListener->onFFCFailed();
}

TEST_F(FFCFailedListenerTest, PassInvalidEventAdapter)
{
    EXPECT_CALL(*mMockIEventQueuePusher, putEvent(_)).Times(0);
    mMockIEventQueuePusher.reset();
    mFFCFailedListener->onFFCFailed();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
