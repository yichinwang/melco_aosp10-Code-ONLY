/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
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

// Cases with different EarlyServicesFinished() notifications
class EarlyServicesFinishedTest : public BootDaemonIntegrationTest {
protected:
    EarlyServicesFinishedTest() { setUserStatusOn(true); }
    ~EarlyServicesFinishedTest() { stopBootDaemon(); }
};

// EarlyServicesFinished received -> Bootd requests startupAnim -> disclaimer -> asseptButton ->
// handOffStartupAndDiDisplayed
TEST_F(EarlyServicesFinishedTest, REF_7659_BootDaemonRequestStartupAnimation)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    sendSwitchOnResponseTrue();
    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    disclaimerRequestExpectation();

    sendVpsReady();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// EarlyRvc on\off -> EarlyServicesFinished received -> Bootd requests startupAnim -> disclaimer ->
// acceptButton -> handOffStartupAndDiDisplayed
TEST_F(EarlyServicesFinishedTest, REF_7659_BootDaemonRequestStartupAnimationWithRvcOn)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,"
                                "REF-7652,REF-16717,REF-16962,REF-28132");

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

    sendEarlyServicesFinished(EarlyServicesAnimType::DisplayedNothing);
    earlyServicesFinishedHandlingExpectation();
    sendSwitchOnResponseTrue();

    startupAnimationRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    disclaimerRequestExpectation();

    sendVpsReady();

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Alternative case related to EarlyServicesFinished notification
// EarlyServicesFinishedStartupAnimationDisplayed() received -> Bootd requests splash screen ->
// disclaimer -> acceptButton -> handOffStartupAndDi
TEST_F(EarlyServicesFinishedTest, REF_16938_BootDaemonRequestSplashScreen)
{
    RecordProperty("linksToDb", "REF-7656,REF-7663,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,"
                                "REF-16717,REF-16962,REF-28132");

    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    sendSwitchOnResponseTrue();
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseTrue();
    disclaimerRequestExpectation();

    sendVpsReady();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
