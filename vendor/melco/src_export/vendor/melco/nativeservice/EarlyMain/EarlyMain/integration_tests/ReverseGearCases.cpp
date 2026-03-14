/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainIntegrationTest.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

class ReverseGearCasesTest : public EarlyMainIntegrationTest {
protected:
    ~ReverseGearCasesTest() { stopEarlyMain(); }
};

// bs -> EarlyCameraReady -> startup requested -> rvcOn -> notify EarlyCamera with rvcOn -> bs
// requested -> rvcOff -> splash -> bootdaemonReady -> EarlyServicesFinished
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_onStartup_BootDaemonReady_not_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptStartupAnimWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());
    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));
    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bs -> EarlyCameraReady -> startup requested -> splash requested -> rvcOn -> notify EarlyCamera
// with rvcOn -> bs -> rvcOff  -> splash from the beginning -> bootdaemon ready -> end sequence
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_on_splash_BootDaemonReady_not_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    // at least one splash frame
    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));
    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bs -> EarlyCameraReady -> startup requested -> splash finished -> rvcOn -> notify EarlyCamera
// with rvcOn -> bs -> rvcOff  -> splash last screeen -> bootdaemon ready -> end sequence
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_afterSplash_BootDaemonReady_not_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    // check that EarlyMain won't finish its work after splash end and give enough time to "display"
    // last splash screen
    ASSERT_FALSE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    checkSplashLastScreenExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// userOff -> bs -> EarlyCameraReady -> rvcOn -> notify EarlyCamera with rvcOn -> bs requested again
// -> BootDaemonReady -> end sequence
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_onBS_BootDaemonReady_not_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(false);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// userOn -> EarlyCameraReady -> startup requested -> bootDaemonReady -> rvcOn BEFORE
// startup finished -> bs requested -> end sequence after rvc Off
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_onStartupAnim_BootDaemonReady_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptStartupAnimWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    // at least first frame of startup anim
    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));
    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOn -> startup -> splash -> rvcOn -> EarlyCamera with rvc status -> bootdatmonReady -> rvcOff
// -> nothing displayed -> earlyServicesFinishedStartupAnimDisplayed
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_onSplash_BootDaemonReady_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    // at least first frame of splash screen
    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));
    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOn -> rvcOn -> bs -> bs for rvc && earlyCamera notification -> EarlyCameraReady -> notify
// EarlyCamera with rvc status -> rvcOff -> startup -> splash -> end sequence
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_on_start_of_cooldboot_BootDaemonReady_not_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    setShiftPositionNormal(false);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitShiftPositionUpdate());

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    checkStartupAnimRequestedExpectation();
    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// userOn -> rvcOn -> bs -> bs for rvc && earlyCamera notification -> EarlyCameraReady -> notify
// EarlyCamera with rvc status -> BootDaemonReady -> rvcOff -> nothing displayed ->
// earlyServicesFinished
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_on_start_of_cooldboot_BootDaemonReady_received)
{
    RecordProperty("linksToDb", "REF-18483,REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    setShiftPositionNormal(false);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitShiftPositionUpdate());

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// userOn -> startup -> splash started -> bootDaemonReady -> terminateEarlyCamera -> rvcOn before
// splash finished -> no camera notification -> black screen -> end sequence
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_on_splash_after_BootDaemonReady)
{
    RecordProperty("linksToDb", "REF-18383,REF-18492,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithBootdReady();
    interruptSplashWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    // at least one frame of splash
    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));
    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));

    ASSERT_TRUE(waitShiftPositionUpdate());

    ASSERT_FALSE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();

    // do not wait rvcOff and finish sequence
    ASSERT_FALSE(waitShiftPositionUpdate());

    // do not waitEarlyCameraFinished or timeout
    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOn -> startup -> splash started -> bootDaemonReady -> userOff -> final black screen ->
// reverse gear -> finish without earlyCamera Finished
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_on_final_black_screen)
{
    setUserStatusOn(true);
    interruptSplashWithBootdReady();
    interruptSplashWithUserOff();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    // at least one frame of splash
    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));
    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));

    ASSERT_TRUE(waitUserStatusUpdate());
    checkBlackScreenRequestedExpectation();

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());

    ASSERT_FALSE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));
    checkBlackScreenRequestedExpectation();

    // do not wait rvcOff and finish sequence
    ASSERT_FALSE(waitShiftPositionUpdate());

    // do not waitEarlyCameraFinished or timeout
    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// startup -> splash -> bootDaemonReady -> terminateEarlyCamera -> reverseGear -> black screen ->
// finish sequence
TEST_F(ReverseGearCasesTest, REF_18385_rvcOn_on_waiting_earlyCameraFinished)
{
    setUserStatusOn(true);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();
    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();

    ASSERT_FALSE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    // do not wait rvcOff and finish sequence
    ASSERT_FALSE(waitShiftPositionUpdate());

    // do not waitEarlyCameraFinished or timeout
    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
