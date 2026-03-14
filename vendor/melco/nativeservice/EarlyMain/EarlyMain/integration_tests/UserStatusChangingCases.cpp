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

class UserStatusChangingCasesTest : public EarlyMainIntegrationTest {
protected:
    ~UserStatusChangingCasesTest() { stopEarlyMain(); }
};

// bs -> bootDaemonReady -> earlyCameraFinished -> earlyServicesFinished
TEST_F(UserStatusChangingCasesTest, REF_18492_userOff_case_earlyCameraFinished)
{
    RecordProperty("linksToDb", "REF-18250,REF-18383,REF-18490");

    setUserStatusOn(false);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// bs -> bootDaemonReady -> terminateEarlyCamera -> earlyCameraFinished timeout ->
// earlyServicesFinished
TEST_F(UserStatusChangingCasesTest, REF_18492_userOff_case_earlyCameraFinished_timeout)
{
    setUserStatusOn(false);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::timeout);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// bs -> bootDaemonReady -> terminateEarlyCamera -> earlyServicesFinished without waitine
// earlyCameraFinished
TEST_F(UserStatusChangingCasesTest, REF_18492_userOff_case_earlyCamera_not_ready)
{
    setUserStatusOn(false);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// bs -> userStatus changed to On -> startup -> splash -> earlyServicesFinishedStartupAndSplash
TEST_F(UserStatusChangingCasesTest, REF_18492_user_status_changed_before_startup_anim)
{
    RecordProperty("linksToDb", "REF-18250,REF-18383,REF-18490");

    setUserStatusOn(false);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// startup -> userOff before splash -> bs -> userOn -> splash from the beginning -> bootDaemonReady
// -> earlyServicesFinishedStartupAndSplash
TEST_F(UserStatusChangingCasesTest, REF_18492_user_status_changed_during_startup_anim)
{
    RecordProperty("linksToDb", "REF-18250,REF-18383,REF-18490");

    setUserStatusOn(true);
    interruptStartupAnimWithUserOff();

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());

    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    // check first frames of startup animation

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bs -> userOn -> startup -> splash to the end -> userOff -> bs -> userOn -> splash from the
// first frame -> bootDaemon ready -> earlyServicesFinishedStartupAndSplash
TEST_F(UserStatusChangingCasesTest, REF_18492_user_status_changed_after_splash_start)
{
    RecordProperty("linksToDb", "REF-18250,REF-18383,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithUserOff();

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    checkStartupAnimRequestedExpectation();

    // check first frames of splash animation

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitUserStatusUpdate());

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bs -> userOn -> startup -> splash to the end -> userOff -> bs -> userOn -> splash from the
// first frame -> bootDaemon ready -> earlyCameraFinished timeout ->
// earlyServicesFinishedStartupAndSplash
TEST_F(UserStatusChangingCasesTest,
       REF_18492_user_status_changed_after_splash_start_earlYCameraFinishedTimeout)
{
    RecordProperty("linksToDb", "REF-18250,REF-18383,REF-18490");

    setUserStatusOn(true);
    interruptSplashWithUserOff();

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    checkStartupAnimRequestedExpectation();

    // check first frames of splash animation

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitUserStatusUpdate());

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));

    // EarlyMain won't finish work without earlyCamera finished or timeout
    ASSERT_FALSE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::timeout);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bs -> userOn -> startup -> splash to the end -> userOff -> bs -> userOn -> splash last frame ->
// bootDaemon ready -> earlyServicesFinishedStartupAndSplash
TEST_F(UserStatusChangingCasesTest, REF_18492_user_status_changed_after_splash_end)
{
    RecordProperty("linksToDb", "REF-18250,REF-18383,REF-18490");

    setUserStatusOn(true);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    checkBlackScreenRequestedExpectation();

    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    // ensure that Earlymain won't finish without bootDaemonReady and give time to last splash frame
    // "finished"
    ASSERT_FALSE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkBlackScreenRequestedExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkSplashLastScreenExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// userOff -> reverseGear On -> bs -> earlyCamera notification -> user On -> wait for
// rvcOff -> startup -> common sequence
TEST_F(UserStatusChangingCasesTest, REF_18250_user_status_On_during_reverse_nothing_displayed)
{
    RecordProperty("linksToDb", "REF-18383,REF-18483,REF-18492,REF-18490");

    setUserStatusOn(false);
    setShiftPositionNormal(false);

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    ASSERT_TRUE(waitShiftPositionUpdate());

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    checkBlackScreenRequestedExpectation();  // after reverse gear On

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_FALSE(waitForHeadersAnim(
        HeadersToAnimType::StartupAnimHeader));  // must not handle userOn while reverse is ON

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());

    checkStartupAnimRequestedExpectation();
    checkSplashScreenRequestedExpectation();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// userOn -> startup -> userOff -> reverseGear On -> bs -> earlyCamera notification -> user On ->
// wait for rvcOff -> splash -> common sequence
TEST_F(UserStatusChangingCasesTest, REF_18250_user_status_On_during_reverse_startup_displayed)
{
    setUserStatusOn(true);
    setShiftPositionNormal(true);
    interruptStartupAnimWithUserOff();

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    checkBlackScreenRequestedExpectation();  // for user off

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    checkBlackScreenRequestedExpectation();  // after reverse gear On

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_FALSE(waitForHeadersAnim(
        HeadersToAnimType::SplashScreenHeader));  // must not handle userOn while reverse is ON

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());

    checkSplashScreenRequestedExpectation();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// userOn -> splash -> userOff -> reverseGear On -> bs -> earlyCamera notification -> user On ->
// wait for rvcOff -> splash -> common sequence
TEST_F(UserStatusChangingCasesTest, REF_18250_user_status_On_during_reverse_splash_requested)
{
    setUserStatusOn(true);
    setShiftPositionNormal(true);
    interruptSplashWithUserOff();

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    checkBlackScreenRequestedExpectation();  // for user off

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    checkBlackScreenRequestedExpectation();  // after reverse gear On

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_FALSE(waitForHeadersAnim(
        HeadersToAnimType::SplashScreenHeader));  // must not handle userOn while reverse is ON

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());

    checkSplashScreenRequestedExpectation();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// userOn -> splash -> bootdReady -> userOff -> earlyCameraFinished -> end sequence
TEST_F(UserStatusChangingCasesTest,
       REF_18250_user_status_Off_during_splash_after_bootD_ready_with_cameraReady)
{
    setUserStatusOn(true);
    setShiftPositionNormal(true);
    interruptSplashWithBootdReady();
    interruptSplashWithUserOff();

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    checkBlackScreenRequestedExpectation();  // for user off

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraFinished);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOn -> splash -> bootdReady -> camera not ready -> userOff -> earlyServicesFinished without
// waiting for earlyCameraFinished or timeout
TEST_F(UserStatusChangingCasesTest,
       REF_18250_user_status_Off_during_splash_after_bootD_ready_with_camera_not_ready)
{
    setUserStatusOn(true);
    setShiftPositionNormal(true);
    interruptSplashWithBootdReady();
    interruptSplashWithUserOff();

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    checkBlackScreenRequestedExpectation();  // for user off

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOn -> splash -> bootdReady -> cameraReady -> userOff -> terminateEarlyCamera ->
// earlyCameraFinished timeout -> end sequence
TEST_F(UserStatusChangingCasesTest,
       REF_18250_user_status_Off_during_splash_after_bootD_ready_with_camera_not_finished)
{
    setUserStatusOn(true);
    setShiftPositionNormal(true);
    interruptSplashWithBootdReady();
    interruptSplashWithUserOff();

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashScreenHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    checkBlackScreenRequestedExpectation();  // for user off

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInBootdEvent(common::InEarlyMainEvent::timeout);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));
}

// userOff -> black screen -> bootDaemonReady -> terminateEarlyCamera -> userOn -> black screen ->
// end sequence after EarlyCameraFinished or timeout
TEST_F(UserStatusChangingCasesTest, REF_18250_userStatusOn_during_waiting_cameraFinished)
{
    setUserStatusOn(false);
    setShiftPositionNormal(true);

    startEarlyMain();
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitUserStatusUpdate());

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));

    setUserStatusOn(true);

    // must not display animation and keep the black screen
    checkStartupAnimFalseExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::timeout);

    freeResourcesExpectation();

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));
}

// userOff -> bs -> EarlyCamera Ready -> bs -> bootDaemonReady received ->
// terminate camera -> earlyServicesFinished -> userStatus changed to ON -> earlyMain DOESN'T handle
// userOn -> endEarlyPhase
TEST_F(UserStatusChangingCasesTest, REF_18383_user_status_On_after_EarlyServicesFinished)
{
    RecordProperty("linksToDb", "REF-18383,REF-18490");

    setUserStatusOn(false);
    setShiftPositionNormal(false);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    ASSERT_TRUE(waitUserStatusUpdate());

    checkBlackScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));

    setUserStatusOn(true);
    ASSERT_FALSE(waitUserStatusUpdate());  // earlyMain mustn't read node's value after
                                           // "EarlyServicesFinished"

    ASSERT_FALSE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));

    freeResourcesExpectation();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
