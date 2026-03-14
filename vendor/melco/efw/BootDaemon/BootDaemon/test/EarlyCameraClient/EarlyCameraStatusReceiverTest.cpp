/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraStatusReceiver.h"

#include "MockIEventReceiver.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::StrictMock;
using ::testing::Test;

class EarlyCameraStatusReceiverTest : public Test {
protected:
    EarlyCameraStatusReceiverTest()
        : mEarlyCameraStatusReceiver{mEventReceiverMock}
    {
    }

    StrictMock<MockIEventReceiver> mEventReceiverMock;
    EarlyCameraStatusReceiver mEarlyCameraStatusReceiver;
};

TEST_F(EarlyCameraStatusReceiverTest, trigger_destructors_for_all_memory_type)
{
    auto earlyCameraReceiver{std::make_unique<EarlyCameraStatusReceiver>(mEventReceiverMock)};
}

TEST_F(EarlyCameraStatusReceiverTest, must_call_send_event_on_cameraStatusOn)
{
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::earlyCamera_On)).Times(1);
    mEarlyCameraStatusReceiver.cameraStatusOn();
}

TEST_F(EarlyCameraStatusReceiverTest, must_call_send_event_on_cameraStatusOff)
{
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::earlyCamera_Off))
        .Times(1);
    mEarlyCameraStatusReceiver.cameraStatusOff();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
