/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisclaimerScreenBuilder.h"
#include "AcceptButtonParam.h"
#include "DisclaimerScreenProperties.h"
#include "HmiScreenEntity.h"
#include "app_consts.h"
#include "libbootd/IEarlyHmiClient.h"
#include <EGLWindowManagerAndroid.h>
#include <ExternalEvent.h>
#include <Timer.h>
#include <TouchEvent.h>
#include <cutils/properties.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::com::mitsubishielectric::ahu::earlyhmi::lib::EGLWindowManagerAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::HmiScreenEntity;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ImageLoader;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ScreenEntity;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::Timer;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::TouchEvent;

static const int TIME_FOR_REFRESH = 120000;  // 0.12 s one Refresh event guaranteed

TEST(Early_HMI_Daemon_Disclaimer_screen, testGetID)
{
    std::shared_ptr<DisclaimerScreenBuilder> builder = std::make_shared<DisclaimerScreenBuilder>();
    ASSERT_EQ(appconsts::SCREEN_ID_DISCLAIMER, builder->getId());
}

TEST(Early_HMI_Daemon_Disclaimer_screen, testBuild)
{
    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

/*
 * If accept button is clicked then event will be posted to the queue
 * Therefore test is passed if the queue is empty
 */
TEST(Early_HMI_Daemon_Disclaimer_screen, clickOnHiddenAcceptButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);
    AcceptButtonParam button;
    std::shared_ptr<TouchEvent> touchEvent = Event::create<TouchEvent>(
        TouchEvent::ACTION_BUTTON_PRESS, button.getX(), button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    ASSERT_EQ(queue->getNextEvent(), nullptr);
}

TEST(Early_HMI_Daemon_Disclaimer_screen, showAcceptButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);

    std::shared_ptr<Event> event =
        Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT);
    screen->notifyEvent(event);
    std::shared_ptr<HmiScreenEntity> hmiScreen = std::static_pointer_cast<HmiScreenEntity>(screen);

    ASSERT_TRUE(hmiScreen->getComponent(appconsts::PARTS_ID_ACCEPT_BUTTON)->isVisible());
    ASSERT_FALSE(hmiScreen->getComponent(appconsts::PARTS_ID_LOADING)->isVisible());
}

TEST(Early_HMI_Daemon_Disclaimer_screen, clickAcceptButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);
    std::shared_ptr<Event> event =
        Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT);
    screen->notifyEvent(event);

    std::shared_ptr<HmiScreenEntity> hmiScreen = std::static_pointer_cast<HmiScreenEntity>(screen);

    ASSERT_TRUE(hmiScreen->getComponent(appconsts::PARTS_ID_ACCEPT_BUTTON)->isVisible());
    ASSERT_FALSE(hmiScreen->getComponent(appconsts::PARTS_ID_LOADING)->isVisible());

    AcceptButtonParam button;
    std::shared_ptr<TouchEvent> touchEvent = Event::create<TouchEvent>(
        TouchEvent::ACTION_BUTTON_PRESS, button.getX(), button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);

    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("DISCLAIMER_IS_READY_TO_END", str);
}

TEST(Early_HMI_Daemon_Disclaimer_screen, acceptButtonDoubleClicked)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);

    std::shared_ptr<Event> event =
        Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT);
    screen->notifyEvent(event);

    std::shared_ptr<HmiScreenEntity> hmiScreen = std::static_pointer_cast<HmiScreenEntity>(screen);

    ASSERT_TRUE(hmiScreen->getComponent(appconsts::PARTS_ID_ACCEPT_BUTTON)->isVisible());
    ASSERT_FALSE(hmiScreen->getComponent(appconsts::PARTS_ID_LOADING)->isVisible());

    AcceptButtonParam button;
    std::shared_ptr<TouchEvent> touchEvent = Event::create<TouchEvent>(
        TouchEvent::ACTION_BUTTON_PRESS, button.getX(), button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);

    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ(str, "DISCLAIMER_IS_READY_TO_END");
}

TEST(Early_HMI_Daemon_Disclaimer_screen, timeoutAcceptButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);

    std::shared_ptr<Event> event =
        Event::create<ExternalEvent>(appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT);
    screen->notifyEvent(event);

    std::shared_ptr<HmiScreenEntity> hmiScreen = std::static_pointer_cast<HmiScreenEntity>(screen);

    ASSERT_TRUE(hmiScreen->getComponent(appconsts::PARTS_ID_ACCEPT_BUTTON)->isVisible());
    ASSERT_FALSE(hmiScreen->getComponent(appconsts::PARTS_ID_LOADING)->isVisible());

    sleep(5);
    screen->deactivate();
    usleep(5000);
    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("DISCLAIMER_IS_READY_TO_END", str);
}

TEST(Early_HMI_Daemon_Disclaimer_screen, notActivatedScreenDeactivate)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);
    screen->deactivate();
    usleep(TIME_FOR_REFRESH);
    EXPECT_EQ(nullptr, queue->getNextEvent());
    EXPECT_EQ(nullptr, queueExt->getNextEvent());
}

TEST(Early_HMI_Daemon_Disclaimer_screen, buttonClickedWithoutShow)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);

    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    AcceptButtonParam button;
    screen->activate();
    usleep(1000);
    std::shared_ptr<HmiScreenEntity> hmiScreen = std::static_pointer_cast<HmiScreenEntity>(screen);

    hmiScreen->getComponent(appconsts::PARTS_ID_LOADING)->setVisible(false);
    hmiScreen->getComponent(appconsts::PARTS_ID_ACCEPT_BUTTON)->setVisible(true);

    std::shared_ptr<TouchEvent> touchEvent = Event::create<TouchEvent>(
        TouchEvent::ACTION_BUTTON_PRESS, button.getX(), button.getY(), button.getTime());
    hmiScreen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    hmiScreen->notifyEvent(touchEvent);
    usleep(100);
    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ(str, "DISCLAIMER_IS_READY_TO_END");
}

TEST(Early_HMI_Daemon_Disclaimer_screen, testBuildEmptyStrings)
{
    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

TEST(Early_HMI_Daemon_Disclaimer_screen, testBuildStringsEqualEmpty)
{
    const std::string ASSETS_ROOT = "/tmp/hmiassets";
    const std::string EMPTY_TEXT = "{\"textName\":\"empty\"}";
    system(("mkdir -p " + ASSETS_ROOT + "/properties/default/default/default/").c_str());
    system(("echo '{\"text1\":" + EMPTY_TEXT + ",\"text2\":" + EMPTY_TEXT +
            ",\"text3\":" + EMPTY_TEXT + "}' > " + ASSETS_ROOT +
            "/properties/default/default/default/disclaimer-layout.json")
               .c_str());

    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
