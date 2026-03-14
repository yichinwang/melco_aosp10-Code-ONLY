/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HmiScreenEntity.h"
#include "ColorLayerComponent.h"
#include "DefaultButton.h"
#include "DisclaimerScreenProperties.h"
#include "EarlyHMIDaemonLog.h"
#include "EventQueue.h"
#include "ImageComponent.h"
#include "LogChecker.h"
#include "TouchEvent.h"
#include "app_consts.h"
#include <EGLWindowManagerAndroid.h>
#include <SystemVarsProvider.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::DisclaimerScreenProperties;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_NOTIFY_EARLY_HMI_READY;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_ACCEPT_BUTTON;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_BACKGROUND;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::PARTS_ID_DISCLAIMER_TEXT;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_DISCLAIMER;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_TRANSPARENT;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::HmiScreenEntity_activate_error;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;

namespace transparentconsts {
static const uint32_t COLOR = 0x00000000;
};

class EventListener {
private:
    int timesAcceptButtonClicked = 0;

public:
    EventListener(std::shared_ptr<EventQueue> eventQueue,
                  std::shared_ptr<EventQueue> eventQueueExternal)
    {
    }

    void acceptButtonClicked() { timesAcceptButtonClicked++; }
    int getTimesAcceptButtonClicked() { return timesAcceptButtonClicked; }
};

class TransparentTouchEventListener {
private:
    int timesOnClickCalled = 0;

public:
    TransparentTouchEventListener() {}

    void onClick(std::shared_ptr<TouchEvent> event) { timesOnClickCalled++; }
    int getTimestimesOnClickCalled() { return timesOnClickCalled; }
};

TEST(libStartupHMI, HmiScreenEntityDestructor)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    HmiScreenEntity* screen =
        new HmiScreenEntity(platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);
    delete screen;
}

TEST(libStartupHMI, testInitHmiScreenEntity)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
}

TEST(libStartupHMI, testActivateWithNullComponentList)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = nullptr;

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
    getLogChecker().clear();
    screen->activate();
    EXPECT_TRUE(getLogChecker().check(HmiScreenEntity_activate_error));
}

TEST(libStartupHMI, testActivateNoComponents)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->activate();
    getLogChecker().clear();
    screen->activate();
    EXPECT_FALSE(getLogChecker().check(HmiScreenEntity_activate_error));
}

TEST(libStartupHMI, testActivate)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(PARTS_ID_BACKGROUND, 0, 0, true, "bg1280x768.png");
    componentList->add(imageComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    screen->activate();
    getLogChecker().clear();
    screen->activate();
    EXPECT_FALSE(getLogChecker().check(HmiScreenEntity_activate_error));
}

TEST(libStartupHMI, testDeactivate)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->deactivate();
    // TODO: check method called
}

TEST(libStartupHMI, testCreateComponentDrawerImage)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ImageComponent> imageComponent =
        std::make_shared<ImageComponent>(PARTS_ID_BACKGROUND, 0, 0, true, "bg1280x768.png");

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    ASSERT_TRUE(screen->createComponentDrawer(imageComponent));
}

TEST(libStartupHMI, testCreateComponentDrawerButton)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    ASSERT_TRUE(screen->createComponentDrawer(buttonComponent));
}

TEST(libStartupHMI, testCreateComponentDrawerColorLayerType)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ColorLayerComponent> screenColorComponent =
        std::make_shared<ColorLayerComponent>(SCREEN_ID_TRANSPARENT, 0, 0, true,
                                              transparentconsts::COLOR);

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_TRANSPARENT, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    ASSERT_TRUE(screen->createComponentDrawer(screenColorComponent));
}

TEST(libStartupHMI, testCreateComponentDrawerTextType)
{
    PlatformType_t platform = PlatformAndroid;
    SystemVarsProvider& system = SystemVarsProvider::getInstance();
    DisclaimerScreenProperties layout(
        *AssetProvider::getInstance().getProperties("disclaimer-layout.json"));
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<TextComponent> textComponent = std::make_shared<TextComponent>(
        PARTS_ID_DISCLAIMER_TEXT, *layout.getText1(), true, layout.getTextLineSpacing());
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);
    ASSERT_TRUE(screen);

    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    ASSERT_TRUE(screen->createComponentDrawer(textComponent));
}

TEST(libStartupHMI, testCreateComponentTextButtonType)
{
    PlatformType_t platform = PlatformAndroid;
    SystemVarsProvider& system = SystemVarsProvider::getInstance();
    DisclaimerScreenProperties layout(
        *AssetProvider::getInstance().getProperties("disclaimer-layout.json"));
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<TextButton> textButtonComponent = std::make_shared<TextButton>(
        PARTS_ID_ACCEPT_BUTTON, true, "acceptButton.png", "acceptButtonPush.png",
        *layout.getAcceptText(), *layout.getAcceptPushedText());
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);
    ASSERT_TRUE(screen);

    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    ASSERT_TRUE(screen->createComponentDrawer(textButtonComponent));
}

TEST(libStartupHMI, testCreateComponentUnknownType)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<Component> component =
        std::make_shared<Component>(SCREEN_ID_TRANSPARENT, 0, 0, true);

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_TRANSPARENT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    ASSERT_FALSE(screen->createComponentDrawer(component));
}

TEST(libStartupHMI, testNotifyEventNotTouch)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->notifyEvent(Event::create<ExternalEvent>(EVENT_ID_NOTIFY_EARLY_HMI_READY));
    ASSERT_FALSE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testNotifyEventButtonPress)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 534, 482, 0));
    ASSERT_TRUE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testNotifyEventButtonRelease)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 534, 482, 0));
    ASSERT_TRUE(buttonComponent->isPressedState());
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 534, 482, 0));
    ASSERT_FALSE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testNotifyEventButtonReleasePrevNotEqual)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    std::shared_ptr<ColorLayerComponent> screenColorComponent =
        std::make_shared<ColorLayerComponent>(SCREEN_ID_TRANSPARENT, 0, 0, true,
                                              transparentconsts::COLOR);
    componentList->add(buttonComponent);
    componentList->add(screenColorComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0));
    ASSERT_FALSE(buttonComponent->isPressedState());
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 534, 482, 0));
    ASSERT_FALSE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testNotifyEventNoSuchComponent)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 482, 0));
    ASSERT_FALSE(buttonComponent->isPressedState());
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 0, 482, 0));
    ASSERT_FALSE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testNotifyEventNoSuchComponentRelease)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 534, 482, 0));
    ASSERT_TRUE(buttonComponent->isPressedState());
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 0, 482, 0));
    ASSERT_FALSE(buttonComponent->isPressedState());
}

TEST(libStartupHMI, testNotifyEventButtonPressWithInfoListener)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ColorLayerComponent> screenColorComponent =
        std::make_shared<ColorLayerComponent>(SCREEN_ID_TRANSPARENT, 0, 0, true,
                                              transparentconsts::COLOR);
    componentList->add(screenColorComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_TRANSPARENT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    std::shared_ptr<TransparentTouchEventListener> listener =
        std::make_shared<TransparentTouchEventListener>();

    screen->registerClickListener(SCREEN_ID_TRANSPARENT, &TransparentTouchEventListener::onClick,
                                  listener);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0));

    EXPECT_EQ(listener->getTimestimesOnClickCalled(), 1);
}

TEST(libStartupHMI, testNotifyEventButtonReleaseWithInfoListener)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();

    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_TRANSPARENT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    std::shared_ptr<EventListener> eventListener =
        std::make_shared<EventListener>(eventQueue, eventQueueExternal);

    screen->registerClickListener(PARTS_ID_ACCEPT_BUTTON, &EventListener::acceptButtonClicked,
                                  eventListener);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 534, 482, 0));
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 534, 482, 0));

    EXPECT_EQ(eventListener->getTimesAcceptButtonClicked(), 1);
}

TEST(libStartupHMI, testNotifyEventButtonReleaseWithClickListener)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ColorLayerComponent> screenColorComponent =
        std::make_shared<ColorLayerComponent>(SCREEN_ID_TRANSPARENT, 0, 0, true,
                                              transparentconsts::COLOR);
    componentList->add(screenColorComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_TRANSPARENT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    std::shared_ptr<TransparentTouchEventListener> listener =
        std::make_shared<TransparentTouchEventListener>();

    screen->registerClickListener(SCREEN_ID_TRANSPARENT, &TransparentTouchEventListener::onClick,
                                  listener);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0));
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 0, 0, 0));

    EXPECT_EQ(listener->getTimestimesOnClickCalled(), 2);
}

TEST(libStartupHMI, testNotifyEventHideScreen)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<ColorLayerComponent> screenColorComponent =
        std::make_shared<ColorLayerComponent>(SCREEN_ID_TRANSPARENT, 0, 0, true,
                                              transparentconsts::COLOR);
    componentList->add(screenColorComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_TRANSPARENT, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->notifyEvent(Event::create<ExternalEvent>(impl::appconsts::EVENT_ID_HIDE_SCREEN));

    std::shared_ptr<TransparentTouchEventListener> listener =
        std::make_shared<TransparentTouchEventListener>();

    screen->registerClickListener(SCREEN_ID_TRANSPARENT, &TransparentTouchEventListener::onClick,
                                  listener);
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0));
    screen->notifyEvent(Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 0, 0, 0));

    EXPECT_EQ(listener->getTimestimesOnClickCalled(), 0);
}

TEST(libStartupHMI, testGetComponent)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);

    screen->notifyEvent(Event::create<ExternalEvent>(impl::appconsts::EVENT_ID_HIDE_SCREEN));

    ASSERT_EQ(screen->getComponent(PARTS_ID_ACCEPT_BUTTON), buttonComponent);
}

TEST(libStartupHMI, testGetComponentWithoutComponent)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    ASSERT_FALSE(screen->getComponent(PARTS_ID_ACCEPT_BUTTON));
}

TEST(libStartupHMI, testWaitForDraw)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();

    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);
    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER_WITH_ACCEPT, componentList, eventQueue);

    ASSERT_TRUE(screen);
    // TODO: call and verify
}

TEST(libStartupHMI, testDrawNoDrawers)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<EGLWindowManagerAndroid> windowManager =
        std::make_shared<EGLWindowManagerAndroid>();
    windowManager->initialize();

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->initialize(std::make_shared<ImageLoader>(), windowManager);

    screen->activate();
    screen->draw();
}

TEST(libStartupHMI, testDraw)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<EGLWindowManagerAndroid> windowManager =
        std::make_shared<EGLWindowManagerAndroid>();
    windowManager->initialize();

    std::shared_ptr<DefaultButton> buttonComponent = std::make_shared<DefaultButton>(
        PARTS_ID_ACCEPT_BUTTON, 534, 482, true, "acceptButton.png", "acceptButtonPush.png");
    componentList->add(buttonComponent);

    std::shared_ptr<HmiScreenEntity> screen = std::make_shared<HmiScreenEntity>(
        platform, SCREEN_ID_DISCLAIMER, componentList, eventQueue);

    ASSERT_TRUE(screen);
    screen->initialize(std::make_shared<ImageLoader>(), windowManager);

    screen->activate();
    screen->draw();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
