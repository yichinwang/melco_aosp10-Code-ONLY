/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/ExternalEventsHandler.h"
#include "EventProcessor/MockEventDispatcher.h"

#include <gtest/gtest.h>
#include <memory>

using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class ExternalEventsHandlerTest : public ::testing::Test {
public:
    ExternalEventsHandlerTest()
        : mEventDispatcher{std::make_shared<MockEventDispatcher>()}
        , mExternalEventsHandler{mEventDispatcher}
    {
    }

    void SetUp() override { ASSERT_NE(mEventDispatcher, nullptr); }

protected:
    std::shared_ptr<MockEventDispatcher> mEventDispatcher;
    ExternalEventsHandler mExternalEventsHandler;
};

TEST_F(ExternalEventsHandlerTest, on_qcarcam_event_received)
{
    EQCarCamEvent wrongEvent{42};

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mExternalEventsHandler.onQCarCamEvent(wrongEvent);

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mExternalEventsHandler.onQCarCamEvent(EQCarCamEvent::EFrameReadyEvent);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::QCarCamError));
    mExternalEventsHandler.onQCarCamEvent(EQCarCamEvent::EErrorEvent);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::QCarCamSignalLost));
    mExternalEventsHandler.onQCarCamEvent(EQCarCamEvent::EInputUnavailableEvent);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::QCarCamSignalValid));
    mExternalEventsHandler.onQCarCamEvent(EQCarCamEvent::EInputAvailableEvent);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::QCarCamStartFailed));
    mExternalEventsHandler.onQCarCamEvent(EQCarCamEvent::EStartFailed);

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mExternalEventsHandler.onQCarCamEvent(EQCarCamEvent::EUndefinedEvent);
}

TEST_F(ExternalEventsHandlerTest, on_earlymain_event_received)
{
    EEarlyMainEvent wrongEvent{42};

    EXPECT_CALL(*mEventDispatcher, pushEvent(_)).Times(0);
    mExternalEventsHandler.onEarlyMainEvent(wrongEvent);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::CameraOff));
    mExternalEventsHandler.onEarlyMainEvent(EEarlyMainEvent::RvcOff);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::CameraOn));
    mExternalEventsHandler.onEarlyMainEvent(EEarlyMainEvent::RvcOn);

    EXPECT_CALL(*mEventDispatcher, pushEvent(EInternalEvent::Terminate));
    mExternalEventsHandler.onEarlyMainEvent(EEarlyMainEvent::Terminate);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
