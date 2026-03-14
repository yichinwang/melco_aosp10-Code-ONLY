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

class TerminationRequestCasesTest : public EarlyMainIntegrationTest {
protected:
};

// userOn -> bs -> startup animation started -> termination request -> terminateEarlyCamera ->
// earlyServicesFinishedStartupAnim
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_startup_anim)
{
    setUserStatusOn(true);
    interruptStartupAnimWithTerminationRequest();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::StartupAnimHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));

    freeResourcesExpectation();
}

// userOn -> bs -> startup -> splash requested -> termination request -> finish sequence
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_splash)
{
    setUserStatusOn(true);
    interruptSplashWithTerminationRequest();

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

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));

    freeResourcesExpectation();
}

// userOn -> bs -> startupAnim -> splash -> splash finished -> user off -> userOn -> splash last
// screen requested -> termination request
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_splash_last_screen)
{
    setUserStatusOn(true);
    interruptSplashLastScreenWithTerminationRequest();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();
    checkSplashScreenRequestedExpectation();

    // confirm thar EarlyMain won't finish sequence and to give time for splash screen "displaying"
    // finishing
    ASSERT_FALSE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    // change user status to Off/On to trigger last splash screen
    setUserStatusOn(false);
    ASSERT_TRUE(waitUserStatusUpdate());

    checkBlackScreenRequestedExpectation();

    setUserStatusOn(true);
    ASSERT_TRUE(waitUserStatusUpdate());

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashLastFrameHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    freeResourcesExpectation();
}

// userOff -> bs -> termination request -> finish sequence
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_bs)
{
    setUserStatusOn(false);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitUserStatusUpdate());

    // confirm thar EarlyMain won't finish sequence and to give time for black screen "displaying"
    ASSERT_FALSE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));

    sendInBootdEvent(common::InEarlyMainEvent::terminationRequest);

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinished));

    freeResourcesExpectation();
}

// userOn -> bs -> startup -> rvcOn -> bs on rvc -> termination request -> finish sequence
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_rvc_during_startup)
{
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

    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    sendInBootdEvent(common::InEarlyMainEvent::terminationRequest);

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));

    freeResourcesExpectation();
}

// userOn -> bs -> startup -> splash requested -> rvcOn -> bs on rvc -> termination request ->
// finish sequence
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_rvc_during_splash)
{
    setUserStatusOn(true);
    interruptSplashWithReverseOn();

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

    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    sendInBootdEvent(common::InEarlyMainEvent::terminationRequest);

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed));

    freeResourcesExpectation();
}

// userOn -> bs -> startup -> splash finished -> rvcOn -> bs on rvc -> reverse off -> last screen ->
// rvcOn -> bs -> termination request -> finish sequence
TEST_F(TerminationRequestCasesTest, REF_18484_termination_request_on_rvc_during_splash_last_frame)
{
    RecordProperty("linksToDb", "REF-18483");

    setUserStatusOn(true);
    interruptSplashLastScreenWithReverseOn();

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();
    checkSplashScreenRequestedExpectation();

    // confirm thar EarlyMain won't finish sequence and to give time for splash screen "displaying"
    ASSERT_FALSE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    setShiftPositionNormal(false);
    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    setShiftPositionNormal(true);
    ASSERT_TRUE(waitShiftPositionUpdate());

    ASSERT_TRUE(waitForHeadersAnim(HeadersToAnimType::SplashLastFrameHeader));

    // DisplayController showBackBuffer
    ASSERT_TRUE(waitForDrmDeviceEvent(DrmDeviceEvents::drmModeSetCrtc));

    ASSERT_TRUE(waitShiftPositionUpdate());
    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOn));

    sendInBootdEvent(common::InEarlyMainEvent::terminationRequest);

    // earlyMain interrupt displaying and finish its work
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_FALSE(waitForTimerEvent(TimerEvents::start));
    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    freeResourcesExpectation();
}

// userOn -> bs -> startup -> splash finished -> terminateEarlyCamera -> termination request ->
// finish sequence
TEST_F(TerminationRequestCasesTest,
       REF_18484_termination_request_during_waiting_earlyCameraFinished)
{
    setUserStatusOn(true);

    startEarlyMain();
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();
    ASSERT_TRUE(waitUserStatusUpdate());

    checkStartupAnimRequestedExpectation();
    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));

    // check that earlyServicesFinished wont't be sent and to give time "finish" splash screen
    ASSERT_FALSE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));

    // start waiting earlyCameraFinished
    sendInBootdEvent(common::InEarlyMainEvent::terminationRequest);

    // earlyMain finish its work without waiting earlyCameraFinished or timeout
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
