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

class NrvcReverseGearNotificationsTest : public BootDaemonIntegrationTest {
public:
    ~NrvcReverseGearNotificationsTest() { stopBootDaemon(); };

    void earlyBootSequenceFull()
    {
        earlyBootSequenceFullState();
        sendSwitchOnResponseTrue();
    }

    void earlyBootSequenceIdle()
    {
        earlyBootSequenceFullState();
        sendSwitchOnResponseFalse();
    }
};

// Full -> earlyServicesFinished -> startupRequested -> rvcDisplayCompleted -> transparent ->
// rvcCancelation -> splash -> disclaimer -> handOffStartupAndDiDisplayed
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_startupAnimation)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16938,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// Full -> earlyServicesFinished -> startupRequested -> rvcDisplayCompleted -> transparent ->
// splashScreenEnd received -> rvcCancelation -> disclaimer -> handOffStartupAndDiDisplayed
TEST_F(NrvcReverseGearNotificationsTest,
       REF_7662_RvcDisplayCompleted_on_startupAnim_splashScreenEnd_onRvc)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    simpleSequenceStartsFromDisclaimer();
}

// Full -> EarlyServicesStartup -> splash requested -> rvcDisplayCompleted -> transparent ->
// rvcCancelation -> splash -> disclaimer -> handOffStartupAndDiDisplayed
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_splash)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16938,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// Full -> earlyServicesFinishedStartupDisplayed -> splash -> rvcDisplayCompleted -> transparent ->
// splashScreenEnd received -> rvcCancelation -> disclaimer -> handOffStartupAndDiDisplayed
TEST_F(NrvcReverseGearNotificationsTest,
       REF_7662_RvcDisplayCompleted_on_splash_and_splashScreenEnd_onRvc)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16938,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// EarlyServicesFinishedStartupAndSplash -> disclaimer requested -> rvcDisplayCompleted ->
// transparent -> rvcCancelation -> disclaimer -> handOffStartupAndDiDisplayed
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_disclaimer)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    disclaimerRequestExpectation();

    sendVpsReady();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// vpsReady -> disclaimer with accept button requested -> rvcCompleted -> transparent ->
// rvcCancelation -> disclaimer with button -> handOffStartupAndDiDisplayed
TEST_F(NrvcReverseGearNotificationsTest,
       REF_7662_RvcDisplayCompleted_on_disclaimer_with_acceptButton)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendVpsReady();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showAcceptButton));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    disclaimerWithButtonRequestExpectation();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// startupAnim requested -> rvcDisplayCompleted -> transparent screen -> vpsReady -> rvcCancelation
// -> handOffStartupAnim
TEST_F(NrvcReverseGearNotificationsTest,
       REF_7662_RvcDisplayCompleted_on_startup_and_vpsReady_on_rvc)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-16938,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendVpsReady();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// splash requested -> rvcDisplayCompleted -> transparent screen -> vpsReady -> rvcCancelation ->
// handOffStartupAnim
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_splash_and_vpsReady_on_rvc)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-16938,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFull();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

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

// UserOff -> BS -> rvcDisplayCompleted -> transparent -> rvcCancelation -> bs -> handOff
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_BS)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendVpsReady();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    blackScreenRequestExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibility);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// UserOff -> BS -> rvc On\Off 0-> bs -> userOn -> di
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_BS_disclaimer_after_userOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseTrue();

    disclaimerRequestExpectation();

    sendVpsReady();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// UserOff -> BS -> rvc On\Off 0-> bs -> userOn -> splash -> di
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_BS_splash_after_userOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16938,REF-7658,REF-7650,"
                                "REF-7652,REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseTrue();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// UserOff -> BS -> rvc On\Off 0-> bs -> userOn -> startup -> di
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_BS_startup_after_userOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseTrue();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    simpleSequenceStartsFromDisclaimer();
}

// User Off -> BS -> user On -> switchOn request -> rvcDisplayCompleted -> transparent ->
// rvcCancelation -> switchOnRequested -> userOn sequence
TEST_F(NrvcReverseGearNotificationsTest,
       REF_7662_UserStatusChanged_on_BS_with_rvcCompleted_while_waiting_switchOnResponse)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// User Off -> BS -> user On -> switchOn request -> rvcDisplayCompleted -> transparent -> vpsReady
// -> rvcCancelation -> BS -> handOff
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_VpsReady_duringRvc_afterBs)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));
    sendVpsReady();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(common::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> userOff -> bs -> userOn -> startupRequested -> rvcDisplayCompleted -> transparent ->
// rvcCancelation -> splash -> handOffStartupAnim
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_idleStartupAnim_after_bs)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-16938,REF-7658,REF-7650,REF-7652,REF-7653,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceIdleState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseFalse();

    startupAnimationRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    simpleSequenceIdleStartsFromSplash();
}

// Idle -> userOff -> bs -> userOn -> splash requested -> rvcDisplayCompleted -> transparent ->
// rvcCancelation -> splash -> handOffStartupAnim
TEST_F(NrvcReverseGearNotificationsTest, REF_7662_RvcDisplayCompleted_on_idleSplash_after_bs)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-16938,REF-7658,REF-7650,REF-7652,REF-7653,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceIdleState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcCancelation);

    simpleSequenceIdleStartsFromSplash();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
