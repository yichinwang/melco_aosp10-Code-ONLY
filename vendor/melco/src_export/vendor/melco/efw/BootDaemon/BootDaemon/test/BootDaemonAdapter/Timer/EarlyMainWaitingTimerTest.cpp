/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainWaitingTimer.h"

#include "MockIEventReceiver.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class EarlyMainWaitingTimerTest : public Test {
protected:
    EarlyMainWaitingTimerTest()
        : mEarlyMainWaitingTimer{mEventReceiverMock, mWaitTime}
    {
    }

    const std::chrono::milliseconds mWaitTime{10};
    NiceMock<MockIEventReceiver> mEventReceiverMock;
    EarlyMainWaitingTimer mEarlyMainWaitingTimer;
};

TEST_F(EarlyMainWaitingTimerTest, trigger_destructors_for_different_memory_types)
{
    auto earlyMainWaitingTimer{
        std::make_unique<EarlyMainWaitingTimer>(mEventReceiverMock, mWaitTime)};
}

TEST_F(EarlyMainWaitingTimerTest, must_not_send_earlyMainWaitingTimeout_if_timer_has_been_stopped)
{
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::earlyMainWaitingTimeout))
        .Times(0);
    mEarlyMainWaitingTimer.start();
    mEarlyMainWaitingTimer.stop();
}

TEST_F(EarlyMainWaitingTimerTest, must_send_earlyMainWaitingTimeout_if_timeout_occured)
{
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::earlyMainWaitingTimeout))
        .Times(1);
    mEarlyMainWaitingTimer.start();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
