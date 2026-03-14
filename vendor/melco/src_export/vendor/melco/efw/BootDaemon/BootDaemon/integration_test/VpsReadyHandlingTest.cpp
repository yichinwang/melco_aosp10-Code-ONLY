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

class VpsReadyHandlingTest : public BootDaemonIntegrationTest {
protected:
    ~VpsReadyHandlingTest() { stopBootDaemon(); }

    void earlyBootSequenceIdleStateRvcOn()
    {
        sendEarlyCameraOn();
        ASSERT_TRUE(waitUserStatusUpdate());

        sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

        surfaceFlingerAvailable();

        cpuComCommunicationStartSequenceIdleState();
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    }

    void earlyBootSequenceFullStateRvcOn()
    {
        sendEarlyCameraOn();
        ASSERT_TRUE(waitUserStatusUpdate());

        sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

        surfaceFlingerAvailable();
        cpuComCommunicationStartSequenceFullState();
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    }

    void earlyServicesFinishedTimeoutTrueExpectation()
    {
        ASSERT_TRUE(waitForOutEarlyCameraEvent(EarlyCameraOutEvents::disconnect, expectedWaitTime));
        ASSERT_TRUE(waitForOutCameraDaemonEvent(bootdcommon::OutBootdEvent::switchCameraRole,
                                                expectedWaitTime));
        ASSERT_TRUE(waitForCpuComEvent(EARLY_START_COMPLETE_NOTIFICATION, expectedWaitTime));
    }

    // wait for expected event for timeout and 500ms to queue work
    std::chrono::milliseconds expectedWaitTime = kEarlyMainWaitTime + kWaitTime;
};

/**
 Idle cases
*/

// Idle -> switchOnRequest sent -> switchOnResponse not received -> vpsReady received ->
// bootDaemonReady -> earlyServicesFinished -> handOff
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_VpsReadyOnIdleStart_NothingDisplayed)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleState();

    // BootDaemon requests switchOnStatus during cooldboot sequence and won't receive response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibility);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> switchOnRequest sent -> switchOnResponse not received -> vpsReady received ->
// bootDaemonReady -> earlyServicesFinishedStartupAnim -> handOffStartupAnim
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_VpsReadyOnIdleStart_StartupAnimOnly)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleState();

    // BootDaemon requests switchOnStatus during cooldboot sequence and won't receive response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> switchOnRequest sent -> switchOnResponse not received -> vpsReady received ->
// bootDaemonReady -> earlyServicesFinishedStartupAndSplash -> handOffStartupAndSplash
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_VpsReadyOnIdleStart_StartupAndSplash)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    startBootDaemon();

    earlyBootSequenceIdleState();

    // BootDaemon requests switchOnStatus during cooldboot sequence and won't receive response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> reverse gear on HU start -> VpsReady -> reverse Off -> earlyServicesFinished ->
// splashScreen requested -> handOffStartupAnim
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_EarlyRvcOnIdle_NothingDisplayed)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-16966,REF-16938,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    // BootDaemon does not request switchOnStatus as VpsReady received
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> reverse gear on HU start -> VpsReady -> reverse Off -> earlyServicesFinishedStartupAnim
// -> splashScreen requested -> handOffStartupAnim
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_EarlyRvcOnIdle_StartupAnimOnly)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-16966,REF-16938,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    // BootDaemon does not request switchOnStatus as VpsReady received
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> reverse gear on HU start -> VpsReady -> reverse Off ->
// earlyServicesFinishedStartupAndSplash -> splashScreen requested -> handOffStartupAnim
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_EarlyRvcOnIdle_StartupAndSplash)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-16966,REF-16938,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    // BootDaemon does not request switchOnStatus as VpsReady received
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> reverse gear on HU start -> VpsReady -> reverse Off -> earlyServicesTimeout ->
// handOffStartupAnim
TEST_F(VpsReadyHandlingTest, REF_7656_EarlyRvcOnIdle_EarlyServicesTimeout)
{
    RecordProperty("linksToDb", "REF-16966,REF-7658,REF-7650,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    earlyServicesFinishedTimeoutTrueExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    // BootDaemon doesn't request any screen
    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

/**
 Full cases
*/

// Full -> switchOnRequest sent -> switchOnResponse not received -> vpsReady received ->
// bootDaemonReady -> earlyServicesFinished -> handOff
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_VpsReadyOnFullStart_NothingDisplayed)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    // BootDaemon requests switchOnStatus during cooldboot sequence and won't receive response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(common::InBootdEvent::splashscreenReadyToEnd, false);

    simpleSequenceStartsFromDisclaimerWithButton();
}

// Full -> switchOnRequest sent -> switchOnResponse not received -> vpsReady received ->
// bootDaemonReady -> earlyServicesFinishedStartupAnim -> handOffStartupAnim
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_VpsReadyOnFullStart_StartupAnimOnly)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    // BootDaemon requests switchOnStatus during cooldboot sequence and won't receive response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    simpleSequenceStartsFromDisclaimerWithButton();
}

// Full -> switchOnRequest sent -> switchOnResponse not received -> vpsReady received ->
// bootDaemonReady -> earlyServicesFinishedStartupAndSplash -> handOffStartupAndSplash
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_VpsReadyOnFullStart_StartupAndSplash)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    // BootDaemon requests switchOnStatus during cooldboot sequence and won't receive response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimerWithButton();
}

// Full -> reverse gear on HU start -> VpsReady -> reverse Off -> earlyServicesFinished ->
// StartupAnim -> disclaimer with Button -> handOffStartupAndDiDisplayed
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_EarlyRvcOnFull_DisplayedNothing)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-7659,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full -> reverse gear on HU start -> VpsReady -> reverse Off -> earlyServicesFinishedStartupAnim
// -> splashScreen -> disclaimer with button -> handOffStartupAndDi
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_EarlyRvcOnFull_StartupAnim)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-16966,REF-16938,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full -> reverse gear on HU start -> VpsReady -> reverse Off ->
// earlyServicesFinishedStartupAndSplash -> disclaimer with button  -> handOffStartupAndDi
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_EarlyRvcOnFull_StartupAndSplash)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full -> reverse gear on HU start -> VpsReady -> reverse Off -> earlyServicesTimeout -> disclaimer
// with button handOffStartupAndDi
TEST_F(VpsReadyHandlingTest, REF_7656_EarlyRvcOnFull_EarlyServicesTimeout)
{
    RecordProperty("linksToDb",
                   "REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullStateRvcOn();

    sendVpsReady();

    sendEarlyCameraOff();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::hideTouchScreen));

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));
    earlyServicesFinishedTimeoutTrueExpectation();

    // BootDaemon does NOT request switchOnStatus after VpsReady()
    ASSERT_FALSE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full->userOff->earlyServicesFinished->bs requested->userOn->switchOn
// response->vpsReady ->startup->disclaimer with button->handOffStartupAndDi
TEST_F(VpsReadyHandlingTest, REF_7656_NOT_WAIT_SWITCHON_UserOff_displayedNothing)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-7659,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();
    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    // BootDaemon request switchOnStatus and receive vpsReady event before switchOn response
    ASSERT_TRUE(waitForCpuComEvent(SWITCHON_STATUS_REQUEST));
    sendVpsReady();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full -> earlyServicesFinished -> startup displayed -> VpsReady -> disclaimer
// with button handOffStartupAndDi
TEST_F(VpsReadyHandlingTest, REF_7656_VpsReadyDuringStartup)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-7659,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();
    sendVpsReady();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    disclaimerWithButtonRequestExpectation();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Full -> earlyServicesFinishedStartup -> splash displayed -> VpsReady -> disclaimer
// with button handOffStartupAndDi
TEST_F(VpsReadyHandlingTest, REF_7656_VpsReadyOnSplashScreen)
{
    RecordProperty("linksToDb", "REF-7663,REF-7664,REF-7661,REF-16938,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();
    sendVpsReady();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    disclaimerWithButtonRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd, false);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

/**
re-notification
*/
// VpsReady after cooldboot end with handOffResponsibility sent
TEST_F(VpsReadyHandlingTest, REF_23393_VpsReady_after_cooldboot_with_handOffResponsibility)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();
    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibility);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));

    // vpsReady second notification
    sendVpsReady();

    ASSERT_TRUE(
        waitForHandOffSending(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed));
}

// VpsReady after cooldboot end with handOffResponsibilityStartupAnimationDisplayed sent
TEST_F(VpsReadyHandlingTest,
       REF_23393_VpsReady_after_cooldboot_with_handOffResponsibilityStartupAnimDisplayed)
{
    RecordProperty("linksToDb", "REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();
    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));

    // vpsReqdy second notification
    sendVpsReady();

    ASSERT_TRUE(
        waitForHandOffSending(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed));
}

// VpsReady after cooldboot end with handOffResponsibilityStartupAnimationDisplayed sent
TEST_F(VpsReadyHandlingTest,
       REF_23393_VpsReady_after_cooldboot_with_handOffResponsibilityStartupAnimAndDiDisplayed)
{
    RecordProperty(
        "linksToDb",
        "REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));

    // vpsReqdy second notification
    sendVpsReady();

    ASSERT_TRUE(
        waitForHandOffSending(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
