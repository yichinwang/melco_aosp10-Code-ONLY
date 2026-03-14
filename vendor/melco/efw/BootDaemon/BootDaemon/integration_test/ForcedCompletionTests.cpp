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

class ForcedCompletionTests : public BootDaemonIntegrationTest {
public:
    ~ForcedCompletionTests() { stopBootDaemon(); };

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

    void forcedCompletionExpectationEarlyServicesFinished(HandOffType type,
                                                          bool needSendVpsReady = true)
    {
        ASSERT_TRUE(waitForHwComposerEvent(HwComposerEvents::enableDisplaying));
        blackScreenRequestExpectation();

        if (needSendVpsReady) {
            sendVpsReady();
        }

        ASSERT_TRUE(waitForHwComposerEvent(HwComposerEvents::enableDisplaying));
        ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::finishRole));
        ASSERT_TRUE(
            waitForOutCameraDaemonEvent(bootdcommon::OutBootdEvent::switchRoleOfTouchControl));

        ASSERT_TRUE(waitForHandOffSending(type));

        ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
    }

    void forcedCompletionExpectationEarlyServicesNotFinished(HandOffType type,
                                                             bool needSendVpsReady = true)
    {
        ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::terminationRequest));

        sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing, false);

        earlyServicesFinishedHandlingExpectation();

        ASSERT_TRUE(
            waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showBlackScreenViaSurfaceflinger));

        if (needSendVpsReady) {
            sendVpsReady();
        }

        ASSERT_TRUE(waitForHwComposerEvent(HwComposerEvents::enableDisplaying));
        ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::finishRole));
        ASSERT_TRUE(
            waitForOutCameraDaemonEvent(bootdcommon::OutBootdEvent::switchRoleOfTouchControl));
        ASSERT_TRUE(waitForHandOffSending(type));

        ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
    }
};

// Full -> SurfaceflingerAvailable -> ForcedCompletion -> send terminationRequest ->
// earlyServicesFinished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_while_waiting_CameraReady_FullState)
{
    RecordProperty("linksToDb", "REF-7658,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer -> ShutdownRequest ->
// cancelShutdownRequest -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_cancel_shutdownAnimationRequest)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");
    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendShutdownAnimationRequest();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(
        bootdcommon::OutBootdEvent::showShutdownAnimationViaSurfaceflinger));

    sendCancelShutdownAnimation();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::cancelShutdownAnimation));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);
}

// Full -> EarlyServicesFinished -> startupRequested ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_StartupAnimation_fullState)
{
    RecordProperty("linksToDb", "REF-7663,REF-7659,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");
    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Full -> EarlyServicesFinished -> splash screen requested ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_SplashScreen_fullState)
{
    RecordProperty("linksToDb",
                   "REF-7663,REF-16938,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// UserOff -> EarlyServicesFinished -> BS requested ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_BlackScreen)
{
    RecordProperty("linksToDb", "REF-7663,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer -> ForcedCompletion -> BS ->
// handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_disclaimer)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");
    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);
}

// UserOff -> EarlyServicesFinishedStartupAndSplash -> BS -> rvcCompleted -> transparentScreen
// requested -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_Rvc_onBlackScreen)
{
    RecordProperty("linksToDb", "REF-7662,REF-7663,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Full -> EarlyCameraOn -> SurfaceflingerAvailable -> CameraReady -> earlyCameraOff ->
// EarlyServicesFinishedStartupAndSplash -> SwitchOnRequest -> rvcCompleted -> transparentScreen
// requested -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests,
       REF_16964_ForcedCompletion_on_rvc_while_waiting_SwitchOnResponse_after_earlyRvc)
{
    RecordProperty("linksToDb",
                   "REF-7662,REF-7663,REF-16966,REF-7650,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    sendEarlyCameraOn();

    earlyBootSequenceFull();

    sendEarlyCameraOff();
    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Idle -> userOff -> EarlyServicesFinishedStartupAnim -> BS -> userOn -> SwitchOnFalse ->
// splashScreen requested -> rvcCompleted -> transparent screen reqiested -> ForcedCompletion -> BS
// -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_splash_Idle)
{
    RecordProperty("linksToDb",
                   "REF-7662,REF-7663,REF-16938,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);  // to reach splash on idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// Idle -> userOff -> EarlyServicesFinishedStartupAnim -> BS -> userOn -> SwitchOnFalse ->
// splashScreen requested -> splashScreenEnd -> rvcCompleted -> transparent screen reqiested ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_after_splash_Idle)
{
    RecordProperty("linksToDb",
                   "REF-7662,REF-7663,REF-16938,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);  // to reach splash on idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// Full -> EarlyServicesFinishedStartupAnim -> splashScreen requested -> rvcCompleted -> transparent
// screen reqiested -> ForcedCompletion -> BS
// -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_on_splash_FullState)
{
    RecordProperty("linksToDb",
                   "REF-7662,REF-7663,REF-16938,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// Full -> EarlyServicesFinished -> startup anim requested -> rvcCompleted -> transparent screen
// reqiested -> ForcedCompletion -> BS
// -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_on_startupAnim_FullState)
{
    RecordProperty("linksToDb",
                   "REF-7662,REF-7663,REF-7659,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Idle -> userOff -> EarlyServicesFinished -> BS -> userOn -> SwitchOnFalse -> startup anim
// requested -> rvcCompleted -> transparent screen reqiested -> ForcedCompletion -> BS ->
// handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_on_startup_Idle)
{
    RecordProperty("linksToDb",
                   "REF-7662,REF-7663,REF-7659,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);  // to reach splash on idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    startupAnimationRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// UserOff -> EarlyServicesFinishedStartupAndSplash -> BS -> userOn -> switchOn request ->
// rvcCompleted -> transparentScreen requested -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests,
       REF_16964_ForcedCompletion_on_rvc_on_waiting_SwitchOnResponse_after_BS)
{
    RecordProperty("linksToDb", "REF-7662,REF-7663,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer -> rvcCompleted -> transparentScreen
// requested -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_on_disclaimer)
{
    RecordProperty(
        "linksToDb",
        "REF-7662,REF-7663,REF-7664,REF-7661,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer -> vpsReady -> acceptButton ->
// rvcCompleted -> transparentScreen requested -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_rvc_on_acceptButton)
{
    RecordProperty(
        "linksToDb",
        "REF-7662,REF-7663,REF-7664,REF-7661,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showAcceptButton));

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::rvcDisplayCompleted);
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::displayTouchViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);
}

// REF-16964
// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer -> shutdownAnimation requested ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_shutdownAnimation)
{
    RecordProperty("linksToDb",
                   "REF-7663,REF-7664,REF-7661,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendShutdownAnimationRequest();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(
        bootdcommon::OutBootdEvent::showShutdownAnimationViaSurfaceflinger));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);
}

// UserOff -> EarlyServicesFinishedStartupAndSplash -> BS -> userOn -> switchOn request ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_waiting_switchOnResponse_after_BS)
{
    RecordProperty("linksToDb", "REF-7663,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility);
}

// Full -> cameraReady -> SwitchOnRequest -> ForcedCompletion -> terminationRequest send ->
// EarlyServicesFinished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests,
       REF_16964_ForcedCompletion_on_waiting_switchOnResponse_afterCameraReady)
{
    RecordProperty("linksToDb", "REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Full -> earlyCameraOn -> CameraReady -> earlyCameraOff -> EarlyServicesFinished ->
// SwitchOnRequest -> ForcedCompletion -> terminationRequest send -> EarlyServicesFinished -> BS ->
// handOffResponsibility
TEST_F(ForcedCompletionTests,
       REF_16964_ForcedCompletion_on_waiting_switchOnResponse_EarlyServicesFinished_on_earlyRvc)
{
    RecordProperty("linksToDb", "REF-16966,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();
    sendEarlyCameraOn();

    earlyBootSequenceFull();

    sendEarlyCameraOff();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(HandOffType::handOffResponsibility, true);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer -> vpsReady -> acceptButton ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_waitAccept)
{
    RecordProperty("linksToDb",
                   "REF-7663,REF-7664,REF-7661,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showAcceptButton));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed, false);
}

// Full -> EarlyCameraOn -> SurfaceflingerAvailable -> ForcedCompletion -> termination request send
// -> earlyServices finished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_waitingCameraReady_while_earlyRvc)
{
    RecordProperty("linksToDb", "REF-16966,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    sendEarlyCameraOn();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Full -> CameraReady -> switchOnTrue -> ForcedCompletion -> termination request send
// -> earlyServices finished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_waitingEarlyServicesFinished_FullState)
{
    RecordProperty("linksToDb", "REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Full -> EarlyCameraOn -> CameraReady ->earlyCameraOff -> bootDaemonReady -> ForcedCompletion ->
// termination request send -> earlyServices finished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests,
       REF_16964_ForcedCompletion_on_waitingEarlyServicesFinished_afterEarlyRvc)
{
    RecordProperty("linksToDb", "REF-16966,REF-7653,REF-16717,REF-16962");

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

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Full -> EarlyCameraOn -> CameraReady -> ForcedCompletion ->
// termination request send -> earlyServices finished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_waiting_earlyCameraOff_on_start)
{
    RecordProperty("linksToDb", "REF-16966,REF-7653,REF-16717,REF-16962");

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

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Full -> CameraReady -> SwitchOnTrue -> bootDaemonReady -> earlyCameraOn -> ForcedCompletion ->
// termination request send -> earlyServices finished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests,
       REF_16964_ForcedCompletion_on_earlyRvc_while_waiting_EarlyServicesFinished)
{
    RecordProperty("linksToDb", "REF-16966,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    sendEarlyCameraOn();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Full -> SurfaceflingerAvailable -> EarlyCameraOn -> ForcedCompletion -> termination request
// sending -> EarlyServicesFinished -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_earlyRvc_while_waiting_CameraReady)
{
    RecordProperty("linksToDb", "REF-16966,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);

    sendEarlyCameraOn();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// Idle -> UserOff -> EarlyServicesFinishedStartupAnim -> BS -> userOn -> SwitchOnFalse ->
// splashScreen requested -> splashScreenEnd -> ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_after_splash_IdleState)
{
    RecordProperty("linksToDb",
                   "REF-7663,REF-16938,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationDisplayed, true);
}

// Full -> EarlyServicesFinishedStartupAnim -> splashScreen requested -> splashScreenEnd ->
// ForcedCompletion -> BS -> handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_after_splash_FullState)
{
    RecordProperty("linksToDb",
                   "REF-7663,REF-16938,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesFinished(
        HandOffType::handOffResponsibilityStartupAnimationDisplayed, true);

    stopBootDaemon();
}

// Idle -> SwithcOnFalse -> ForcedCompletion -> termination request send -> BS ->
// handOffResponsibility
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_on_waiting_VpsReady_on_start_IdleState)
{
    RecordProperty("linksToDb", "REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseFalse();

    sendForcedCompletion();

    forcedCompletionExpectationEarlyServicesNotFinished(HandOffType::handOffResponsibility, true);
}

// cooldboot sequence finished -> handOffResponsibility
// BootDaemon in waitSuspend
TEST_F(ForcedCompletionTests, REF_16964_ForcedCompletion_after_and_of_cooldboot_sequence)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, true);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    sendForcedCompletion();

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
