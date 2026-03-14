/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonIntegrationTest.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

// Test cases for combination with earlyCamera and CameraDaemon events
class DifferentReverseCamerasCombinationTest : public BootDaemonIntegrationTest {
public:
    ~DifferentReverseCamerasCombinationTest() { stopBootDaemon(); };

    void earlyBootSequenceIdle()  // without default EarlyCamera status
    {
        ASSERT_TRUE(waitUserStatusUpdate());

        sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

        surfaceFlingerAvailable();
        cpuComCommunicationStartSequenceIdleState();

        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    }

    void earlyBootSequenceFull()  // without default EarlyCamera status
    {
        ASSERT_TRUE(waitUserStatusUpdate());

        sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

        surfaceFlingerAvailable();
        cpuComCommunicationStartSequenceFullState();

        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    }
};

// EarlyRvc on Idle -> splash screen -> rvcComplete -> rvcCancelation -> splash
TEST_F(DifferentReverseCamerasCombinationTest,
       REF_16938_RvcDisplayCompleted_on_idleSplash_after_earlyRvcOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7662,REF-7663,REF-16966,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera On/Off
    sendEarlyCameraOn();
    earlyBootSequenceIdle();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();

    // NRV camera On/ff
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    simpleSequenceIdleStartsFromSplash();
}

// EarlyCameraOn on start CB -> rvc off  -> rvcOn on WaitVpsReadyOnIdle
TEST_F(DifferentReverseCamerasCombinationTest,
       REF_16938_RvcDisplayCompleted_on_waiting_vpsReady_after_earlyRvcOn_idle_state)
{
    RecordProperty("linksToDb", "REF-7656,REF-7662,REF-7663,REF-16966,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera on/off
    sendEarlyCameraOn();
    earlyBootSequenceIdle();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    // NRV camera on/off
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();

    sendVpsReady();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// EarlyCameraOn -> off -> rvc on startup + vpsReady while rvc
TEST_F(DifferentReverseCamerasCombinationTest,
       REF_16938_RvcDisplayCompleted_on_FullStartupAnim_after_earlyRvc)
{
    RecordProperty("linksToDb", "REF-7656,REF-7662,REF-7663,REF-7659,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera on/off
    sendEarlyCameraOn();
    earlyBootSequenceFull();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseTrue();

    startupAnimationRequestExpectation();

    // NRV camera on/off
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendVpsReady();
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// EarlyCameraOn -> off -> rvc on splash + vpsReady while rvc
TEST_F(DifferentReverseCamerasCombinationTest,
       REF_16938_RvcDisplayCompleted_on_FullSplash_after_earlyRvc)
{
    RecordProperty("linksToDb", "REF-7656,REF-7662,REF-7663,REF-16966,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    sendEarlyCameraOn();

    earlyBootSequenceFull();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseTrue();

    splashScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendVpsReady();
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// EarlyCameraOn-off branch -> sendSwitchOn -> rvcCompleted -> rvcCancelation
TEST_F(DifferentReverseCamerasCombinationTest,
       REF_7664_RvcDisplayCompleted_on_waiting_switchOnResponse_after_earlyRvc)
{
    RecordProperty("linksToDb", "REF-7656,REF-7662,REF-7663,REF-7659,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera on/off
    sendEarlyCameraOn();
    earlyBootSequenceFull();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    // NRV camera on/off
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    sendSwitchOnResponseTrue();
    startupAnimationRequestExpectation();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    simpleSequenceStartsFromDisclaimer();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
