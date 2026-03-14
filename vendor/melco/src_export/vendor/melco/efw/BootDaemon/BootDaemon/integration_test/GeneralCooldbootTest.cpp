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

// BootDaemon request disclaimer -> acceptButton -> send HandOffStartupAndDi
class GeneralCooldbootTest : public BootDaemonIntegrationTest {
protected:
    GeneralCooldbootTest() { setUserStatusOn(true); }
    ~GeneralCooldbootTest() { stopBootDaemon(); }
};

TEST_F(GeneralCooldbootTest, REF_16967_GeneralCooldbootFullState)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-7664,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);
    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);

    sendSwitchOnResponseTrue();
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

    disclaimerRequestExpectation();

    sendVpsReady();
    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::disclaimerReadyToEnd);

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationAndDiDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

TEST_F(GeneralCooldbootTest, REF_16967_GeneralCooldbootFullStateWaitCameraReady)
{
    RecordProperty(
        "linksToDb",
        "REF-7656,REF-7663,REF-7664,REF-7658,REF-7650,REF-7652,REF-16717,REF-16962,REF-28132");

    startBootDaemon();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraDaemonSubscribed);

    sendInEarlyHmiEvent(bootdcommon::InBootdEvent::notifyEarlyHmiReady);

    sendEarlyCameraOff();

    surfaceFlingerAvailable();
    cpuComCommunicationStartSequenceFullState();

    sendInCameraDaemonEvent(bootdcommon::InBootdEvent::cameraReady);
    sendSwitchOnResponseTrue();
    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAndSplash);
    earlyServicesFinishedHandlingExpectation();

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
