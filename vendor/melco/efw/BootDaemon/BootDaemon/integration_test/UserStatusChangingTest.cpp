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

class UserStatusChangingTest : public BootDaemonIntegrationTest {
public:
    ~UserStatusChangingTest() { stopBootDaemon(); }
};

// userOff -> sendBootDaemonReady -> userOn -> earlyServicesFinishedStartupAndSplash -> disclaimer
// -> button -> handOffStartupAndDiDisplayed
TEST_F(
    UserStatusChangingTest,
    REF_7664_BootDaemonDisplaysDisclaimer_after_userStatusChanging_while_waiting_EarlyServicesFinished)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7661,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash, false);
    earlyServicesFinishedHandlingExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// userOff -> earlyServicesFinishedStartupAndSplash -> userOn on BS -> disclaimer -> button ->
// handOffStartupAndDiDisplayed

TEST_F(UserStatusChangingTest, REF_7664_BootDaemonDisplaysDisclaimer_after_userStatusChanging_on_BS)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();
    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// userOn -> requested Disclaimer -> userOff -> userOn on BS -> disclaimer -> vpsREady ->
// handOffStartupAndDiDisplayed
TEST_F(UserStatusChangingTest,
       REF_7664_BootDaemonDisplaysDisclaimer_after_userStatusChanging_on_disclaimer)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// userOff -> EarlyServicesFinishedStartupAnim -> userOn on BS -> splash -> disclaimer -> button ->
// handOffStartupAndDiDisplayed
TEST_F(UserStatusChangingTest, REF_16938_BootDaemonDisplaysSplash_after_userStatusChanging_on_BS)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendSwitchOnResponseTrue();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// userOff -> userOn on waiting EarlyServicesFinishedStartupAnim -> splash -> disclaimer -> button
// -> handOffStartupAndDiDisplayed
TEST_F(
    UserStatusChangingTest,
    REF_16938_BootDaemonDisplaysSplash_after_userStatusChanging_while_waiting_EarlyServicesFinished)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly, false);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// earlyServicesFinished -> startupAnim requested -> userOff -> BS -> userOn -> splash -> disclaimer
// -> button -> handOffStartupAndSplash
TEST_F(UserStatusChangingTest,
       REF_16938_BootDaemonDisplaysSplash_after_userStatusChaning_on_startupAnim)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7659,REF-7658,REF-7650,"
                                "REF-7652,REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();
    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();
    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseTrue();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// splash requested by BootDaemon FULL state -> userOff -> bs -> userOn -> disclaimer -> vpsReady ->
// handOffStartupAndSplash
TEST_F(UserStatusChangingTest,
       REF_16938_BootDaemonDisplaysDisclaimer_after_userStatusChanging_on_splash_full_state)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();
    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();
    setUserStatusOn(true);

    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseTrue();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// splash requested by BootDaemon Idle state -> userOn on BS -> splash -> handOffStartupDisplayed
TEST_F(UserStatusChangingTest,
       REF_16938_BootDaemonDisplaysSplashScreen_after_userStateChanging_on_splashScreen_Idle_state)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-7658,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceIdleState();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();
    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseFalse();
    // to make BootDaemon request splashScreen on Idle

    splashScreenRequestExpectation();
    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();
    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());
    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);
    sendSwitchOnResponseFalse();

    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// userOff -> blackScreen -> vpsReady -> handOffResponsibility
TEST_F(UserStatusChangingTest, REF_7653_BootDaemonDisplaysBlackScreenOnly)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7663,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();
    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibility);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// disclaimer requested -> userOff -> vpsReady -> handOffStartupAndDiDisplayed
TEST_F(UserStatusChangingTest,
       REF_7653_BootDaemonDisplaysOnlyBs_after_userStatusChanging_on_disclaimer)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-7664,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();

    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// disclaimer with button -> userOff -> vpsReady -> handOffStartupAndDiDisplayed
TEST_F(UserStatusChangingTest,
       REF_7653_BootDaemonDisplaysOnlyBs_after_userStatusChanging_on_disclaimer_with_button)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-7664,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();
    sendVpsReady();
    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::showAcceptButton));

    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();

    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// userOff -> userOn on waiting EarlyServicesFinished -> startup -> disclaimer -> button
// -> handOffStartupAndDiDisplayed
TEST_F(
    UserStatusChangingTest,
    REF_7659_BootDaemonDisplaysStartupAnim_after_userStatusChanging_while_waiting_EarlyServicesFinished)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing, false);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    simpleSequenceStartsFromDisclaimer();
}

// userOff -> earlyServicesFinished -> BS -> userOn -> startup -> disclaimer -> button
// -> handOffStartupAndDiDisplayed
TEST_F(UserStatusChangingTest,
       REF_7659_BootDaemonDisplaysStartupAnimation_after_userStatusChanging_on_BS)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7659,REF-7658,REF-7650,"
                                "REF-7652,REF-7653,REF-16717,REF-16962,REF-28132");

    setUserStatusOn(false);
    startBootDaemon();

    earlyBootSequenceFullState();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    blackScreenRequestExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    sendSwitchOnResponseTrue();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    simpleSequenceStartsFromDisclaimer();
}

// startup anim requested -> userOff -> bs -> vpsReady -> handOffStartupDisplayed
TEST_F(UserStatusChangingTest,
       REF_16963_BootDaemonDisplaysOnlyStartupAnim_after_userStatusChanging_onStartupAnim)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7659,REF-7658,REF-7650,REF-7652,REF-7653,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();

    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();

    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// splash requested -> userOff -> bs -> vpsReady -> handOffStartupDisplayed
TEST_F(UserStatusChangingTest,
       REF_16963_BootDaemonDisplaysOnlySplash_after_userStatusChanging_on_splash)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-16938,REF-7658,REF-7650,REF-7652,REF-7653,"
                                "REF-16717,REF-16962,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceFullState();
    sendSwitchOnResponseTrue();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();

    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    blackScreenRequestExpectation();

    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
