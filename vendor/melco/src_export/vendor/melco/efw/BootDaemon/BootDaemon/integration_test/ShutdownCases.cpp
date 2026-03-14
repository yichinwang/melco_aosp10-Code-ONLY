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

class ShutdownCases : public BootDaemonIntegrationTest {
public:
    ~ShutdownCases() { stopBootDaemon(); };

    void endSequenceStartsFromBS(HandOffType type, bool needSendVpsReady = true)
    {
        blackScreenRequestExpectation();
        if (needSendVpsReady) {
            sendVpsReady();
        }

        sendEndEarlyHmi(type);

        ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
    }

    void shutdownAnimationExpectation()
    {
        ASSERT_TRUE(waitForOutEarlyHmiEvent(
            bootdcommon::OutBootdEvent::showShutdownAnimationViaSurfaceflinger));
        ASSERT_TRUE(waitForCpuComMainStatusNotification(SHOW_DATA));
    }

    void cancelShutdownAnimationExpectation()
    {
        ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::cancelShutdownAnimation));

        sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd, false);

        ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));
    }
};

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer requested -> shutdown animation
// requested -> BS -> handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_on_disclaimer)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,"
                                "REF-7655,REF-7651,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendShutdownAnimationRequest();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer requested -> vpsReady -> disclaimer
// withButton -> shutdown animation requested -> BS -> handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_on_disclaimer_with_button)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,"
                                "REF-7655,REF-7651,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showAcceptButton));

    sendShutdownAnimationRequest();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed,
                            false);
}

// Full -> EarlyServicesFinished -> startup requested -> shutdown animation requested -> BS ->
// handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_on_startupAnimation)
{
    RecordProperty("linksToDb", "REF-7663,REF-7661,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,"
                                "REF-7655,REF-7651,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendShutdownAnimationRequest();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibility);
}

// Full -> EarlyServicesFinishedStartupAnim -> splash requested -> shutdown animation requested ->
// BS -> handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_on_splash)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,REF-7655,REF-7651,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    sendShutdownAnimationRequest();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// Full -> userOff -> EarlyServicesFinished -> userOn Idle-> startup requested -> shutdown
// animation requested->BS->handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_on_startupAnimation_Idle)
{
    RecordProperty("linksToDb", "REF-7663,REF-7661,REF-7659,REF-7658,REF-7650,REF-7652,REF-7653,"
                                "REF-16962,REF-7655,REF-7651,REF-28132");

    setUserStatusOn(false);  // to reach case with startupAnim on Idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    startupAnimationRequestExpectation();

    sendShutdownAnimationRequest();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibility);
}

// Idle -> userOff -> EarlyServicesFinishedStartupAnim -> userOn
// -> splash requested -> shutdown animation requested -> BS ->
// handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_on_splash_Idle)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,REF-7655,REF-7651,REF-28132");

    setUserStatusOn(false);  // to reach case with startupAnim on Idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();

    sendShutdownAnimationRequest();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// Idle -> userOff -> EarlyServicesFinishedStartupAnim -> userOn
// -> splash requested -> splashScreenReadyToEnd -> shutdown
// animation requested -> BS -> handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_after_splash_Idle)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,REF-7655,REF-7651,REF-28132");

    setUserStatusOn(false);  // to reach case with startupAnim on Idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendShutdownAnimationRequest();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// UserOff -> bs requested -> userOn -> switchOn request ->
// shutdownRequested -> shutdownAnim -> bs /->handOff
TEST_F(ShutdownCases, REF_7665_ShutdownAnimation_requested_while_waiting_SwitchOn_afterBs)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,REF-7655,REF-7651,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);

    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendShutdownAnimationRequest();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::shutdownScreenDisplayEnd);

    ASSERT_TRUE(waitForCpuComMainStatusNotification(HIDE_DATA));

    endSequenceStartsFromBS(HandOffType::handOffResponsibilityStartupAnimationDisplayed);
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer
// requested -> shutdown animation requested -> cancel shutdown ->
// disclaimer -> handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_disclaimer)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,REF-16962,"
                                "REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// Full -> EarlyServicesFinishedStartupAndSplash -> disclaimer
// requested -> vpsReady -> disclaimer withButton -> shutdown
// animation requested -> cancel -> disclaimer withButton ->
// handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_disclaimerWithButton)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16962,REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showAcceptButton));

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    disclaimerWithButtonRequestExpectation();

    sendVpsReady();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full -> EarlyServicesFinished -> startup requested -> shutdown
// animation requested -> splash -> disclaimer -> handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_startupAnim_fullState)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7659,REF-7658,REF-7650,"
                                "REF-7652,REF-16962,REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// Full -> EarlyServicesFinishedStartupAnim -> splash requested ->
// shutdown animation requested -> cancel -> splash -> disclaimer
// -> handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_splash_fullState)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16962,REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// Idle -> userOff -> EarlyServicesFinished -> userOn -> startup
// requested -> shutdown animation requested -> cancel -> splash
// -> handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_startup_Idle)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,"
                                "REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(false);  // to reach case with startupAnim on Idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    startupAnimationRequestExpectation();

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    simpleSequenceIdleStartsFromSplash();
}

// Idle -> userOff -> EarlyServicesFinishedStartupAnim -> userOn
// -> splash requested -> shutdown animation requested -> cancel
// -> splash -> handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_splash_Idle)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,"
                                "REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(false);  // to reach case with splash on Idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    simpleSequenceIdleStartsFromSplash();
}

// Idle -> userOff -> EarlyServicesFinishedStartupAnim -> userOn
// -> splash requested -> splashScreenReadyToEnd -> shutdown
// animation requested -> cancel -> splash -> handOff
TEST_F(ShutdownCases, REF_7654_CancelShutdownAnimation_after_splashEnd_Idle)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,"
                                "REF-7655,REF-7651,REF-7649,REF-28132");

    setUserStatusOn(false);  // to reach case with splash on Idle
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendShutdownAnimationRequest();
    shutdownAnimationExpectation();

    sendCancelShutdownAnimation();
    cancelShutdownAnimationExpectation();

    simpleSequenceIdleStartsFromSplash();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
