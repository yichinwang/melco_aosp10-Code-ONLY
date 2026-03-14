/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/InternalEventPusher.h"
#include "EventProcessor/MockEventDispatcher.h"

#include <gtest/gtest.h>
#include <memory>
#include <vector>

namespace {
using com::mitsubishielectric::ahu::earlycamera::EInternalEvent;

const std::vector<EInternalEvent> internalEvents{
    EInternalEvent::CameraOff,          EInternalEvent::CameraOn,
    EInternalEvent::Terminate,          EInternalEvent::QCarCamSignalLost,
    EInternalEvent::QCarCamSignalValid, EInternalEvent::QCarCamStartFailed,
    EInternalEvent::QCarCamError,       EInternalEvent::BootDaemonSubscribed,
    EInternalEvent::ScreenOn,           EInternalEvent::ScreenOff,
    EInternalEvent::UndefinedEvent};
}  // namespace

using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class InternalEventPusherTest : public ::testing::Test {
public:
    InternalEventPusherTest()
        : mEventDispatcher{std::make_shared<MockEventDispatcher>()}
        , mInternalEventPusher{mEventDispatcher}
    {
    }

    void SetUp() override { ASSERT_NE(mEventDispatcher, nullptr); }

protected:
    std::shared_ptr<MockEventDispatcher> mEventDispatcher;
    InternalEventPusher mInternalEventPusher;
};

TEST_F(InternalEventPusherTest, event_to_push_received)
{
    for (auto event : internalEvents) {
        EXPECT_CALL(*mEventDispatcher, pushEvent(event));
        mInternalEventPusher.pushEvent(event);
    }
}

TEST_F(InternalEventPusherTest, wrong_event_received)
{
    EInternalEvent wrongEvent{42};

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mInternalEventPusher.pushEvent(wrongEvent);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
