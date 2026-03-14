/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/CameraModeContext.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"

using ::testing::Mock;
using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class ChatteringEventNotifierTest : public ::testing::Test {
protected:
    ChatteringEventNotifierTest()
        : mChatteringNotifier{mQueue}
    {
    }

    std::shared_ptr<MockIEventQueuePusher<InternalCameraEvent>> mQueue =
        std::make_shared<MockIEventQueuePusher<InternalCameraEvent>>();

    CameraModeContext mChatteringNotifier;
};

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_notStarted)
{
    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::NONE)))
        .Times(0);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_after_activatedstarted)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_shiftLeverPositionPark)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(0);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_after_activatedmanuallystarted)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_after_activatedengstarted)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedEngMode, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_after_updatedstarted)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_after_startedwithoutActivated)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(0);

    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onChatteringEnabled_after_started_stopped)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(0);

    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_started_optional)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam1));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::OptionCam1)))
        .Times(1);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_started_optional1_started_optional2)
{
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::OptionCam1));

    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam1));

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::OptionCam1)))
        .Times(1);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::OptionCam2)))
        .Times(1);

    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::OptionCam2));

    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam2));
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_double_started)
{
    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
    mChatteringNotifier.onChatteringActivated();

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(2);

    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_started_with_reset_event)
{
    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::NONE)))
        .Times(0);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
    mChatteringNotifier.onChatteringRejected();
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_started_with_reset_event_shiftLeverPositionPark)
{
    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::NONE)))
        .Times(0);

    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();
    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_started_stopped_started)
{
    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    Mock::VerifyAndClearExpectations(&*mQueue);

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);
    mChatteringNotifier.onChatteringActivated();
    Mock::VerifyAndClearExpectations(&*mQueue);

    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    mChatteringNotifier.onChatteringActivated();

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}

TEST_F(ChatteringEventNotifierTest, onCameraEvent_unavailable_stopped_started)
{
    mChatteringNotifier.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mChatteringNotifier.onChatteringActivated();

    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::MainCam)))
        .Times(1);
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUnavailable, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mChatteringNotifier.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}
