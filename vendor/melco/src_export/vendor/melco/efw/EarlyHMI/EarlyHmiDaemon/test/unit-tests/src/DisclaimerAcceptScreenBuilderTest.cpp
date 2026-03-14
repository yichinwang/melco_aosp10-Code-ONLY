/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisclaimerAcceptScreenBuilder.h"
#include "AcceptButtonParam.h"
#include "AssetProvider.h"
#include "DisclaimerScreenProperties.h"
#include "SystemVarsProvider.h"
#include "app_consts.h"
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
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ImageLoader;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformEarlyDrm;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ScreenEntity;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::TouchEvent;

static const int TIME_FOR_REFRESH = 120000;  // 0.12 s one Refresh event guaranteed

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, testGetID)
{
    std::shared_ptr<DisclaimerAcceptScreenBuilder> builder =
        std::make_shared<DisclaimerAcceptScreenBuilder>();
    ASSERT_EQ(appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT, builder->getId());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, testBuild)
{
    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, clickAcceptButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);

    // need for start Timers
    screen->ScreenEntity::activate();
    AcceptButtonParam button;

    std::shared_ptr<TouchEvent> touchEvent = Event::create<TouchEvent>(
        TouchEvent::ACTION_BUTTON_PRESS, button.getX(), button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    screen->deactivate();

    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("DISCLAIMER_IS_READY_TO_END", str);
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, acceptButtonDoubleClicked)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);

    // need for start Timers
    screen->ScreenEntity::activate();
    AcceptButtonParam button;
    std::shared_ptr<TouchEvent> touchEvent = Event::create<TouchEvent>(
        TouchEvent::ACTION_BUTTON_PRESS, button.getX(), button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);

    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("DISCLAIMER_IS_READY_TO_END", str);

    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);
    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, button.getX(),
                                           button.getY(), button.getTime());
    screen->notifyEvent(touchEvent);

    ASSERT_EQ(queueExt->getNextEvent(), nullptr);
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, timeoutAcceptButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);
    std::shared_ptr<ScreenEntity> screenWillDeactivate =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);
    // Screen should be intialized before activating
    // otherwise drawDestination will be null which causes NPE
    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    screenWillDeactivate->initialize(std::make_shared<ImageLoader>(),
                                     std::make_shared<EGLWindowManagerAndroid>());
    screen->activate();
    screenWillDeactivate->activate();
    sleep(5);
    screenWillDeactivate->deactivate();
    usleep(5000);
    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("DISCLAIMER_IS_READY_TO_END", str);
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, notActivatedScreenDeactivate)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);
    screen->deactivate();
    usleep(TIME_FOR_REFRESH);
    EXPECT_EQ(nullptr, queue->getNextEvent());
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, clickAcceptButtonWithoutActivated)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);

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

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, testBuildEmptyStrings)
{
    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformEarlyDrm;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

TEST(Early_HMI_Daemon_Disclaimer_screen_with_Accept_button, testBuildStringsEqualEmpty)
{
    const std::string ASSETS_ROOT = "/tmp/hmiassets";
    const std::string EMPTY_TEXT = "{\"textName\":\"empty\"}";
    system(("mkdir -p " + ASSETS_ROOT + "/properties/default/default/default/").c_str());
    system(("echo '{\"text1\":" + EMPTY_TEXT + ",\"text2\":" + EMPTY_TEXT +
            ",\"text3\":" + EMPTY_TEXT + "}' > " + ASSETS_ROOT +
            "/properties/default/default/default/disclaimer-layout.json")
               .c_str());

    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformEarlyDrm;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<DisclaimerAcceptScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
    system(("rm -rf " + ASSETS_ROOT).c_str());
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
