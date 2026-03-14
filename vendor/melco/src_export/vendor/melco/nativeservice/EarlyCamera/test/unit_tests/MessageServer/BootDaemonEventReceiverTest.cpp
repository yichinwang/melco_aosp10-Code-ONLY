/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/BootDaemonEventReceiver.h"
#include "EventProcessor/InternalEventPusher.h"
#include "EventProcessor/MockIInternalEventPusher.h"

#include <gtest/gtest.h>
#include <memory>

using ::testing::_;
using ::testing::Values;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class BootDaemonEventReceiverTest : public ::testing::TestWithParam<EInternalEvent> {
public:
    BootDaemonEventReceiverTest()
        : mEventDispatcher{std::make_shared<MockIInternalEventPusher>()}
        , mEventPusher{std::make_unique<InternalEventPusher>(mEventDispatcher)}
    {
    }

    void SetUp() override
    {
        EXPECT_NE(mEventDispatcher, nullptr);
        EXPECT_NE(mEventPusher, nullptr);
    }

protected:
    std::shared_ptr<MockIInternalEventPusher> mEventDispatcher;
    std::unique_ptr<InternalEventPusher> mEventPusher;
    std::shared_ptr<BootDaemonEventReceiver> mBootDaemonEventReceiver;
};

TEST_F(BootDaemonEventReceiverTest,
       BootDaemonSubscribed_event_received_when_InternalEventPusher_is_nullptr)
{
    mBootDaemonEventReceiver = std::make_shared<BootDaemonEventReceiver>(nullptr);
    EXPECT_NE(mBootDaemonEventReceiver, nullptr);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::BootDaemonSubscribed)).Times(0);
    mBootDaemonEventReceiver->onEventReceived(EInternalEvent::BootDaemonSubscribed);
}

TEST_F(BootDaemonEventReceiverTest, BootDaemonSubscribed_event_received)
{
    mBootDaemonEventReceiver = std::make_shared<BootDaemonEventReceiver>(std::move(mEventPusher));
    EXPECT_NE(mBootDaemonEventReceiver, nullptr);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::BootDaemonSubscribed));
    mBootDaemonEventReceiver->onEventReceived(EInternalEvent::BootDaemonSubscribed);
}

TEST_F(BootDaemonEventReceiverTest, wrong_event_received)
{
    EInternalEvent wrongEvent{42};

    mBootDaemonEventReceiver = std::make_shared<BootDaemonEventReceiver>(std::move(mEventPusher));
    EXPECT_NE(mBootDaemonEventReceiver, nullptr);

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mBootDaemonEventReceiver->onEventReceived(wrongEvent);
}

INSTANTIATE_TEST_CASE_P(EInternalEventParamsInstantiate,
                        BootDaemonEventReceiverTest,
                        Values(EInternalEvent::CameraOff,
                               EInternalEvent::CameraOn,
                               EInternalEvent::QCarCamSignalLost,
                               EInternalEvent::QCarCamSignalValid,
                               EInternalEvent::QCarCamStartFailed,
                               EInternalEvent::QCarCamError,
                               EInternalEvent::ScreenOn,
                               EInternalEvent::ScreenOff,
                               EInternalEvent::UndefinedEvent,
                               EInternalEvent::Terminate));

TEST_P(BootDaemonEventReceiverTest, other_internal_events_received)
{
    EInternalEvent event = GetParam();

    mBootDaemonEventReceiver = std::make_shared<BootDaemonEventReceiver>(std::move(mEventPusher));
    EXPECT_NE(mBootDaemonEventReceiver, nullptr);

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mBootDaemonEventReceiver->onEventReceived(event);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
