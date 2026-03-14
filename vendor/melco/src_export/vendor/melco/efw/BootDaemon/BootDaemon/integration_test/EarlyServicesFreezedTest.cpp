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

class EarlyServicesFreezedTest : public BootDaemonIntegrationTest {
protected:
    ~EarlyServicesFreezedTest() { stopBootDaemon(); }

    // wait for expected event for timeout and 500ms to queue work
    std::chrono::milliseconds expectedWaitTime = kEarlyMainWaitTime + kWaitTime;

    void earlyServicesFinishedFalseExpectation()
    {
        ASSERT_FALSE(
            waitForOutEarlyCameraEvent(EarlyCameraOutEvents::disconnect, expectedWaitTime));
        ASSERT_FALSE(waitForOutCameraDaemonEvent(bootdcommon::OutBootdEvent::switchCameraRole,
                                                 expectedWaitTime));
        ASSERT_FALSE(waitForCpuComEvent(EARLY_START_COMPLETE_NOTIFICATION, expectedWaitTime));
    }

    void earlyServicesFinishedTrueExpectation()
    {
        ASSERT_TRUE(waitForOutEarlyCameraEvent(EarlyCameraOutEvents::disconnect, expectedWaitTime));
        ASSERT_TRUE(waitForOutCameraDaemonEvent(bootdcommon::OutBootdEvent::switchCameraRole,
                                                expectedWaitTime));
        ASSERT_TRUE(waitForCpuComEvent(EARLY_START_COMPLETE_NOTIFICATION, expectedWaitTime));
    }

    void startSequenceFull()
    {
        ASSERT_TRUE(waitUserStatusUpdate());

        sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

        sendEarlyCameraOff();

        surfaceFlingerAvailable();
        cpuComCommunicationStartSequenceFullState();
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
        sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    }
};

// bootdReady -> earlyServicesFinished() not received -> timeout occured -> disclaimer ->
// acceptButton -> handOffStartupAndDi
TEST_F(EarlyServicesFreezedTest, REF_23408_BootDaemonNotWaitForEarlyServicesFinishedOnFullState)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    startSequenceFull();
    sendSwitchOnResponseTrue();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    // the EarlyServicesFinished not received, the sequence must be continued after EarlyMain
    // waiting timeout occured
    earlyServicesFinishedTrueExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// bootdReady -> earlyServicesFinished() not received -> vpsReady -> timeout occured -> displayed
// nothing -> handoffStartupAndDiDisplayed
TEST_F(EarlyServicesFreezedTest,
       REF_23408_BootDaemonNotWaitForEarlyServicesFinishedOnFullStateVpdReadyReceived)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-7664,REF-7661,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    startSequenceFull();
    sendSwitchOnResponseTrue();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));
    sendVpsReady();

    // the EarlyServicesFinished not received, the sequence must be continued after EarlyMain
    // waiting timeout occured
    earlyServicesFinishedTrueExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// bootdReady -> rvcOn -> timeout not occured -> rvcOff -> timeout not occured ->
// earlyServicesFinished() not received -> disclaimer -> acceptButton -> handOffStartupAndDi
TEST_F(EarlyServicesFreezedTest, REF_23408_BootDaemonNotWaitEarlyServicesFinishedWhileRvcOnOnFull)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();

    startSequenceFull();

    sendSwitchOnResponseTrue();
    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));
    // the EarlyServicesFinished not received
    sendEarlyCameraOn();

    // timer must not be started and the sequence must not be continued while EarlyCameraOn
    earlyServicesFinishedFalseExpectation();

    sendEarlyCameraOff();

    // timer must be restarted of EarlyCameraOff()
    earlyServicesFinishedTrueExpectation();

    simpleSequenceStartsFromDisclaimer();
}

// rvcOn -> bootdReady -> timeout not occured -> rvcOff -> timeout not occured ->
// earlyServicesFinished() not received -> disclaimer -> acceptButton -> handOffStartupAndDi
TEST_F(EarlyServicesFreezedTest, REF_23408_BootDaemonNotWaitEarlyServicesFinishedOnEarlyRvcOnFull)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7664,REF-7661,REF-16966,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962");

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
    // the EarlyServicesFinished not received
    // timer must not be started and the sequence must not be continued while EarlyCameraOn
    earlyServicesFinishedFalseExpectation();

    sendEarlyCameraOff();

    // timer must be restarted of EarlyCameraOff()
    earlyServicesFinishedTrueExpectation();

    sendSwitchOnResponseTrue();

    simpleSequenceStartsFromDisclaimer();
}

// Idle state
// bootdReady -> earlyServicesFinished() not received-> timeout occured -> splash screen ->
// handOffStartupAnim
TEST_F(EarlyServicesFreezedTest, REF_23408_BootDaemonNotWaitEarlyServicesFinishedOnIdleState)
{
    RecordProperty("linksToDb", "REF-7656,REF-7658,REF-7650,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceIdleState();
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    sendSwitchOnResponseFalse();
    sendVpsReady();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    // the EarlyServicesFinished not received, the sequence must be continued after EarlyMain
    // waiting timeout occured
    earlyServicesFinishedTrueExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> bootdReady -> rvcOn -> vpsREady -> timeout not occured -> rvcOff -> timeout not occured
// -> earlyServicesFinished() not received -> handOffStartup
TEST_F(EarlyServicesFreezedTest, REF_23408_BootDaemonNotWaitEarlyServicesFinishedWhileRvcOnOnIdle)
{
    RecordProperty("linksToDb", "REF-7656,REF-16966,REF-7658,REF-7650,REF-16717,REF-16962");

    setUserStatusOn(true);
    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceIdleState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    sendSwitchOnResponseFalse();
    sendVpsReady();

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));
    // the EarlyServicesFinished not received
    sendEarlyCameraOn();

    // timer must not be started and the sequence must not be continued while EarlyCameraOn
    earlyServicesFinishedFalseExpectation();

    sendEarlyCameraOff();

    // timer must be restarted of EarlyCameraOff()
    earlyServicesFinishedTrueExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// bootdReady -> rvcOn -> timeout not occured -> rvcOff -> timeout not occured ->
// earlyServicesFinished() not received -> splash screen -> handOffStartup
TEST_F(EarlyServicesFreezedTest, REF_23408_BootDaemonNotWaitEarlyServicesFinishedEarlyRvcOnOnIdle)
{
    RecordProperty("linksToDb",
                   "REF-7656,REF-16966,REF-16938,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962");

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
    earlyServicesFinishedFalseExpectation();

    sendEarlyCameraOff();

    // timer must be restarted of EarlyCameraOff()
    earlyServicesFinishedTrueExpectation();

    sendSwitchOnResponseFalse();

    splashScreenRequestExpectation();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::splashscreenReadyToEnd, false);

    sendSwitchOnResponseFalse();
    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// Idle -> rvcOn start -> vpsReady -> bootdReady -> rvcOff -> timeout occured -> handOffStartup
// without any screens
TEST_F(EarlyServicesFreezedTest, REF_23408_EarlyServicesFreezed_on_Idle_earlyRvc_case)
{
    RecordProperty("linksToDb", "REF-7656,REF-16966,REF-7658,REF-7650,REF-16717,REF-16962");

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
    earlyServicesFinishedFalseExpectation();

    sendVpsReady();

    sendEarlyCameraOff();

    // the EarlyServicesFinished not received, the sequence must be continued after EarlyMain
    // waiting timeout occured
    earlyServicesFinishedTrueExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// userOff case
TEST_F(EarlyServicesFreezedTest, REF_23408_EarlyServicesFreezed_on_userOff)
{
    RecordProperty("linksToDb", "REF-7656,REF-7658,REF-7650,REF-7652,REF-7653,REF-16717,REF-16962");

    setUserStatusOn(false);
    startBootDaemon();

    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    ASSERT_TRUE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    // the EarlyServicesFinished not received, the sequence must be continued after EarlyMain
    // waiting timeout occured
    earlyServicesFinishedTrueExpectation();

    blackScreenRequestExpectation();
    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibility);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
