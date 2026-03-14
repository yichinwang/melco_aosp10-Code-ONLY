/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/EventQueue/EventTypes/InternalCameraEventAdapter.h"
#include "Camera/EventQueue/MockIEventQueue.h"

using testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class InternalCameraEventAdapterTest : public ::testing::Test {
protected:
    void SetUp() override{};
    std::shared_ptr<MockIEventQueue<InternalCameraEvent>> mEventQueue =
        std::make_shared<MockIEventQueue<InternalCameraEvent>>();
    InternalCameraEventAdapter mInternalCameraEventAdapter{mEventQueue, ECameraTarget::MainCam};
};

TEST_F(InternalCameraEventAdapterTest, operators)
{
    InternalCameraEvent mInternalCameraEvent{ECameraEvent::ECameraOpened, ECameraTarget::MainCam};
    EXPECT_CALL(*mEventQueue.get(), putEvent(mInternalCameraEvent));
    mInternalCameraEventAdapter.putEvent(ECameraEvent::ECameraOpened);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
