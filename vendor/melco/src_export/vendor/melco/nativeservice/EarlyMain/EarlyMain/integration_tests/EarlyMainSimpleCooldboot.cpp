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

class EarlyMainSimpleCooldbootTest : public EarlyMainIntegrationTest {
public:
    ~EarlyMainSimpleCooldbootTest() { stopEarlyMain(); }
};

// bootDaemon subscribed -> bs -> startup -> splash -> bootDaemonReady -> terminate earlyCamera ->
// earlyCameraFinished -> freeResources -> earlyServicesFinished
TEST_F(EarlyMainSimpleCooldbootTest, REF_18491_Simple_cooldboot_userOn_earlyCameraNotReady)
{
    RecordProperty("linksToDb", "REF-18383,REF-18492,REF-18490,REF-18384");

    setUserStatusOn(true);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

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

// bootDaemon subscribed -> earlyCameraReady -> reverse status notification -> bs -> startup ->
// splash -> bootDaemonReady -> terminate earlyCamera -> earlyCameraFinished -> freeResources ->
// earlyServicesFinished
TEST_F(EarlyMainSimpleCooldbootTest, REF_18491_Simple_cooldboot_userOn_earlyCameraReady)
{
    RecordProperty("linksToDb", "REF-18383,REF-18492,REF-18490,REF-18384");

    setUserStatusOn(true);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    checkBlackScreenRequestedExpectation();

    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);
    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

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

// bootDaemon subscribed -> not sent earlyCameraReady -> bs -> startup -> splash -> bootDaemonReady
// -> terminateEarlyCamera -> don't wait for earlyCameraFinished -> free resources ->
// earlyServicesFinished
TEST_F(EarlyMainSimpleCooldbootTest, REF_18491_Simple_cooldboot_camera_not_ready_not_finished)
{
    setUserStatusOn(true);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);

    checkBlackScreenRequestedExpectation();

    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    // not timeout or earlyCameraFinished

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

// bootDaemon subscribed -> earlyCameraReady -> bs -> startup -> splash -> bootDaemonReady
// -> terminateEarlyCamera -> earlyCameraFinished tomeout occured -> free resources ->
// earlyServicesFinished
TEST_F(EarlyMainSimpleCooldbootTest, REF_18491_Simple_cooldboot_camera_ready_not_finished)
{
    setUserStatusOn(true);

    startEarlyMain();
    ASSERT_TRUE(waitUserStatusUpdate());
    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraSubscribed);
    sendInEarlyCameraEvent(common::InEarlyMainEvent::earlyCameraReady);

    checkBlackScreenRequestedExpectation();

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::rvcOff));

    checkStartupAnimRequestedExpectation();

    checkSplashScreenRequestedExpectation();

    sendInBootdEvent(common::InEarlyMainEvent::bootDaemonReady);

    ASSERT_TRUE(waitForOutEarlyCameraEvent(common::OutEarlyMainEvent::terminateEarlyCamera));
    ASSERT_TRUE(waitForTimerEvent(TimerEvents::start));
    sendInBootdEvent(common::InEarlyMainEvent::timeout);

    freeResourcesExpectation();

    ASSERT_TRUE(
        waitForOutBootdEvent(common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash));
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
