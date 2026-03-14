/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/MessageReceiver.h"
#include "MessageServer/MockIEventReceiver.h"
#include "MessageServer/MockISubscriptionManager.h"

#include <gtest/gtest.h>
#include <vector>

using ::testing::Values;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class MessageReceiverTest : public ::testing::TestWithParam<EInternalEvent> {
public:
    MessageReceiverTest()
        : mEventReceiver{}
        , mSubscriptionManager{}
        , mMessageReceiver{mEventReceiver, mSubscriptionManager}
    {
    }

protected:
    MockIEventReceiver mEventReceiver;
    MockISubscriptionManager mSubscriptionManager;
    MessageReceiver mMessageReceiver;
};

TEST_F(MessageReceiverTest, BootDaemonSubscribed_event_received)
{
    int clientId{42};
    EInternalEvent event{EInternalEvent::BootDaemonSubscribed};

    EXPECT_CALL(mSubscriptionManager, onSubscribe(clientId, event));
    EXPECT_CALL(mEventReceiver, onEventReceived(event));
    mMessageReceiver.onMessageReady(clientId, event);
}

INSTANTIATE_TEST_CASE_P(EInternalEventParamsInstantiate,
                        MessageReceiverTest,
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

TEST_P(MessageReceiverTest, other_events_received)
{
    int clientId{42};
    EInternalEvent event = GetParam();

    EXPECT_CALL(mSubscriptionManager, onSubscribe(clientId, event)).Times(0);
    EXPECT_CALL(mEventReceiver, onEventReceived(event));
    mMessageReceiver.onMessageReady(clientId, event);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
