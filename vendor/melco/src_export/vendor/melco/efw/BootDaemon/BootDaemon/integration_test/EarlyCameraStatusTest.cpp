/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonIntegrationTest.h"

#include "UserStatusWaiter.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class EarlyCameraStatusTest : public BootDaemonIntegrationTest {
public:
    ~EarlyCameraStatusTest() { stopBootDaemon(); }
};

// earlyCameraOn -> EarlyHmiReady -> Surfaceflinger Available -> transparent -> earlyCameraOff ->
// hide transparent -> CameraReady -> bootdReady -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_EarlyCameraOn_on_BootDaemon_start)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera on/off
    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);
    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyCameraOn on start -> transparent screen -> cameraReady -> bootDaemon ready ->
// earlyServicesFinished -> hide transparent screen -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_CameraReady_on_EarlyCameraOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera on
    sendEarlyCameraOn();

    ASSERT_TRUE(waitUserStatusUpdate());
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);
    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    // earlyCamera off
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyHmiReady -> Surfaceflinger Available -> earlyCameraOn -> transparent -> cameraReady ->
// bootDaemonReady -> earlyCameraOff -> hide transparent -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_EarlyCameraOn_after_surfaceflinger_available)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    // earlyCamera On
    sendEarlyCameraOn();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    // earlyCamera Off
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyHmiReady -> Surfaceflinger Available -> earlyCameraOn -> transparent -> earlyCameraOff ->
// hide transparent -> CameraReady -> bootdReady -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_EarlyCameraOn_before_CameraReady)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    // earlyCamera on/off
    sendEarlyCameraOn();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    sendSwitchOnResponseTrue();
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyCameraOn -> EarlyHmiReady -> Surfaceflinger Available -> transparent -> earlyCameraOff ->
// hide transparent -> CameraReady -> bootdReady -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_EarlyCameraOn_before_CameraReadyOnStart)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    // earlyCamera on/off
    sendEarlyCameraOn();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);
    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyCameraOn -> EarlyHmi -> Surfaceflinger -> transparent -> rvcOff -> hideTransparent ->
// switchOn requested -> rvcOn -> transparent -> rvcOff -> hide -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_EarlyCameraOn_on_switchOn_waiting)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    // earlyCamera on/off
    sendEarlyCameraOn();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    // earlyCamera on/off
    sendEarlyCameraOn();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyHmi -> Surfaceflinger -> switchOn requested -> rvcOn -> transparent -> switchOn received ->
// rvcOff -> hide -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_16966_SwitchOnReceived_during_earlyRvcOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    // earlyCamera on/off
    sendEarlyCameraOn();
    sendSwitchOnResponseTrue(false);
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendSwitchOnResponseTrue();
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyCameraOn while waiting EarlyServicesFinished on start -> RvcOff before EarlyServices
// Finished
TEST_F(EarlyCameraStatusTest, REF_16966_EarlyCameraOn_Off_while_waiting_earlyServicesFinished)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    // earlyCamera on/off
    sendEarlyCameraOn();
    sendSwitchOnResponseTrue(false);
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// BootDaemon ready -> earlyCameraOn -> transparent -> earlyCameraOff -> hide transparent ->
// earlyServicesFinished -> simple cooldboot
TEST_F(EarlyCameraStatusTest, REF_7659_EarlyCameraOn_after_bootDaemonReady)
{
    RecordProperty("linksToDb", "REF-23408,REF-7656,REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,"
                                "REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");
    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendSwitchOnResponseTrue();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    // earlyCamera on/off
    sendEarlyCameraOn();
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// Full EarlyCameraOn on start CB -> rvc off  -> EarlyMain noting displayed
TEST_F(EarlyCameraStatusTest, REF_7659_EarlyCameraOn_on_start_EarlyMainDisplayedNothing)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");
    setUserStatusOn(true);
    startBootDaemon();

    // earlyCamera on
    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    // earlyCameraOff
    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing, false);
    earlyServicesFinishedHandlingExpectation();

    sendSwitchOnResponseTrue();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    simpleSequenceStartsFromDisclaimer();
}

// EarlyCameraOn on start CB -> rvc off  -> EarlyMain noting displayed
TEST_F(EarlyCameraStatusTest, REF_7659_EarlyCameraOn_EarlyMainDisplayedNothing)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-16968,REF-28132");
    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendSwitchOnResponseTrue();

    sendEarlyCameraOn();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    // end of cooldboot
    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing, false);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    simpleSequenceStartsFromDisclaimer();
}

// EarlyRvc on Idle -> splash screen
TEST_F(EarlyCameraStatusTest, REF_16938_EarlyCameraOn_Idle_state)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-16966,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");
    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendEarlyCameraOn();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceIdleState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();

    sendSwitchOnResponseFalse();

    simpleSequenceIdleStartsFromSplash();
}

// Full EarlyCameraOn on start CB -> rvc off  -> EarlyMain startup only
TEST_F(EarlyCameraStatusTest, REF_16938_EarlyCameraOn_on_start_EarlyMainDisplayedAnim)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");
    setUserStatusOn(true);
    startBootDaemon();
    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly, false);
    earlyServicesFinishedHandlingExpectation();

    sendSwitchOnResponseTrue();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseTrue();
    simpleSequenceStartsFromDisclaimer();
}

// Idle EarlyCameraOn on start CB -> rvc off  -> EarlyMain startup only
TEST_F(EarlyCameraStatusTest, REF_16938_EarlyCameraOn_Idle_state_EarlyMainDisplayedAnim)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7663,REF-16966,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceIdleState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly, false);
    earlyServicesFinishedHandlingExpectation();

    sendSwitchOnResponseFalse();

    simpleSequenceIdleStartsFromSplash();
}

// Full-> EarlyCameraOn on start CB -> rvc off  -> vps ready before any screen
TEST_F(EarlyCameraStatusTest,
       REF_7664_EarlyCameraOn_on_start_vpsReady_while_earlyCameraOn_FullState)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();

    disclaimerWithButtonRequestExpectation();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> EarlyCameraOn on start CB -> rvc off  -> vps ready before any screen
TEST_F(EarlyCameraStatusTest,
       REF_7664_EarlyCameraOn_on_start_vpsReady_while_earlyCameraOn_IdleState)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-16966,REF-16938,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceIdleState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceIdleStartsFromSplash();
}

// EarlyCameraOn on start CB -> rvc off  -> vps ready before any screen
TEST_F(EarlyCameraStatusTest,
       REF_7664_EarlyCameraOn_on_waiting_CameraReady_and_vpsReady_while_earlyCameraOn)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7663,REF-16966,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendEarlyCameraOn();
    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimerWithButton();
}

// EarlyCameraOn on start CB -> rvc off  -> rvcOn while waiting switchOn -> vps received while rvc
TEST_F(EarlyCameraStatusTest, REF_7664_EarlyCameraOn_and_VpsReady_while_waiting_switchOnRequest)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7663,REF-16966,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendEarlyCameraOn();
    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimerWithButton();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
