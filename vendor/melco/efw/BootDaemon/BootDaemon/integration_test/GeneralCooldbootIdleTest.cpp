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

class GeneralCooldbootIdleTest : public BootDaemonIntegrationTest {
public:
    ~GeneralCooldbootIdleTest() { stopBootDaemon(); };
};

// Simple cooldboot in Idle state: UserOn -> Surfaceflinger available -> cameraReady ->
// switchOnStatusFalse -> wait VpsReady -> handOff
TEST_F(GeneralCooldbootIdleTest, REF_7656_SimpleIdleCooldboot)
{
    RecordProperty("linksToDb",
                   "REF-7663,REF-7658,REF-7650,REF-16717,REF-16962,REF-16968,REF-28132");

    setUserStatusOn(true);
    startBootDaemon();

    earlyBootSequenceIdleState();
    sendSwitchOnResponseFalse();

    // must wait for VpsReady and don't finish earlyMain

    ASSERT_FALSE(waitForOutEarlyMainEvent(EarlyMainOutEvents::bootDaemonReady));

    ASSERT_FALSE(waitForOutEarlyCameraEvent(EarlyCameraOutEvents::disconnect));
    ASSERT_FALSE(waitForOutCameraDaemonEvent(bootdcommon::OutBootdEvent::switchCameraRole));
    ASSERT_FALSE(waitForCpuComEvent(EARLY_START_COMPLETE_NOTIFICATION));

    sendVpsReady();

    sendEarlyServicesFinished(EarlyServicesAnimType::StartupAnimOnly);
    earlyServicesFinishedHandlingExpectation();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

// userOff -> Surfaceflinger available -> cameraReady -> request
// BlackScreen -> vpsReady -> handOff
TEST_F(GeneralCooldbootIdleTest, REF_16968_UserOff_IdleCooldboot)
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

    sendVpsReady();

    sendEndEarlyHmi(HandOffType::handOffResponsibilityStartupAnimationDisplayed);

    ASSERT_TRUE(waitForOutEarlyHmiEvent(bootdcommon::OutBootdEvent::endScreen));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
