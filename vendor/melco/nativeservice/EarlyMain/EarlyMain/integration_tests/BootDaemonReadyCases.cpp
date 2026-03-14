/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainIntegrationTest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

class BootDaemonReadyCasesTest : public EarlyMainIntegrationTest {
protected:
    ~BootDaemonReadyCasesTest() { stopEarlyMain(); }
};

// REF-18383_BootDaemonReady_during_splash_screen_displaying
// bs -> EarlyCamera Ready -> bs -> startup -> splash requested -> bootDaemonReady received ->
// splash completed -> terminate camera -> earlyCameraFinished -> freeResources ->
// earlyServicesFinished
TEST_F(BootDaemonReadyCasesTest, REF_18383_BootDaemonReady_during_splash_screen_displaying)
{
    RecordProperty("linksToDb", "REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithBootdReady();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());
    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);
    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bs -> EarlyCamera Ready -> bs -> startup requested -> bootDaemonReady received -> startup
// completed -> splash -> terminate camera -> earlyCameraFinished -> freeResources ->
// earlyServicesFinished
TEST_F(BootDaemonReadyCasesTest, REF_18383_BootDaemonReady_during_startup_screen_displaying)
{
    RecordProperty("linksToDb", "REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptStartupAnimWithBootdReady();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());
    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// usrOff -> bs -> EarlyCamera Ready -> bs -> bootDaemonReady received ->
// terminate camera -> earlyCameraFinished -> freeResources -> earlyServicesFinished
TEST_F(BootDaemonReadyCasesTest, REF_18383_BootDaemonReady_on_user_off_on_nothing_displayed)
{
    RecordProperty("linksToDb", "REF-18250,REF-18490");

    setUserStatusOn(false);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// usrOn -> bs -> EarlyCamera Ready -> startup -> userOff -> bs -> bootDaemonReady received ->
// terminate camera -> earlyCameraFinished -> freeResources -> earlyServicesFinishedStartupAndSplash
TEST_F(BootDaemonReadyCasesTest, REF_18383_BootDaemonReady_on_user_off_startup_displayed)
{
    RecordProperty("linksToDb", "REF-18250,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptStartupAnimWithUserOff();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitUserStatusUpdate());  // userOff

    checkBlackScreenRequestedExpectation();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// usrOn -> bs -> EarlyCamera Ready -> startup -> userOff -> bs -> bootDaemonReady received ->
// terminate camera -> earlyServicesFinishedStartupAndSplash -> endEarlyPhase
TEST_F(BootDaemonReadyCasesTest, REF_18383_BootDaemonReady_on_user_off_splash_displayed)
{
    RecordProperty("linksToDb", "REF-18250,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithUserOff();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());
    checkStartupAnimRequestedExpectation();

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitUserStatusUpdate());
    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOn -> rvcOn -> bs -> bs for reverse -> bootDaemonReady -> EarlyMain must immidiatelly finish
// sequence
TEST_F(BootDaemonReadyCasesTest, REF_18383_BootDaemonReady_on_reverse_gear_with_camera_not_ready)
{
    RecordProperty("linksToDb", "REF-18492,REF-18490");

    setUserStatusOn(true);
    setShiftPositionNormal(false);
    interruptStartupAnimWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitUserStatusUpdate());

    checkBlackScreenRequestedExpectation();  // in displayRvc

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    // earlyMain not wait for shiftPosition changing
    freeResourcesExpectation();
    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
