/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ScreenEntity.h"
#include "AnimationScreenEntity.h"
#include "AssetFileCreator.h"
#include "AssetProvider.h"
#include "ExternalEvent.h"
#include "app_consts.h"
#include <EventQueue.h>
#include <TransitionalEvent.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::
    EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SHUTDOWN_ANIMATION;
using com::mitsubishielectric::ahu::earlyhmi::lib::screenconsts::ScreenState;
using namespace com::mitsubishielectric::ahu::earlyhmi::lib;

static const int32_t STUB_FPS = 30;

class EventListener {
private:
    int callCounterActivate = 0;
    int callCounterDeactivate = 0;

public:
    EventListener(std::shared_ptr<EventQueue> eventQueue,
                  std::shared_ptr<EventQueue> eventQueueExternal)
    {
    }

    void activated() { callCounterActivate++; }
    void deactivated() { callCounterDeactivate++; }
    int getCallCounterActivate() { return callCounterActivate; }
    int getCallCounterDeactivate() { return callCounterDeactivate; }
};
class ShutdownAnimationEventListener {
private:
    int callCounterCancelShutdownAnimation = 0;

public:
    ShutdownAnimationEventListener(std::shared_ptr<EventQueue> eventQueueExternal,
                                   std::shared_ptr<AnimationScreenEntity> screenEntity)
    {
    }

    void cancelShutdownAnimation(std::shared_ptr<ExternalEvent> event)
    {
        callCounterCancelShutdownAnimation++;
    }
    int getCallCounterCancelShutdownAnimation() { return callCounterCancelShutdownAnimation; }
};
TEST(libStartupHMI, notifyEventNotExternalEvent)
{
    std::shared_ptr<ScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    EXPECT_TRUE(screenEntity);
    screenEntity->notifyEvent(Event::create<TransitionalEvent>(0));
}

TEST(libStartupHMI, notifyEventExternalEvent)
{
    std::shared_ptr<ScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    EXPECT_TRUE(screenEntity);
    screenEntity->notifyEvent(Event::create<ExternalEvent>(EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END));
}

TEST(libStartupHMI, notifyEventExternalEventWithListener)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();

    std::shared_ptr<AnimationScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    std::shared_ptr<ShutdownAnimationEventListener> eventListener =
        std::make_shared<ShutdownAnimationEventListener>(eventQueueExternal, screenEntity);
    EXPECT_TRUE(screenEntity);
    screenEntity->registerExternalEventListener(
        EVENT_ID_CANCEL_SHUTDOWN_ANIMATION,
        &ShutdownAnimationEventListener::cancelShutdownAnimation, eventListener);
    screenEntity->notifyEvent(Event::create<ExternalEvent>(EVENT_ID_CANCEL_SHUTDOWN_ANIMATION));
    EXPECT_EQ(eventListener->getCallCounterCancelShutdownAnimation(), 1);
}

TEST(libStartupHMI, activateNoStateChangeListeners)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<EventListener> eventListener =
        std::make_shared<EventListener>(eventQueue, eventQueueExternal);
    std::shared_ptr<ScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    EXPECT_TRUE(screenEntity);
    screenEntity->activate();
    EXPECT_EQ(eventListener->getCallCounterActivate(), 0);
    EXPECT_EQ(eventListener->getCallCounterDeactivate(), 0);
}

TEST(libStartupHMI, activateWithStateChangeListener)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<EventListener> eventListener =
        std::make_shared<EventListener>(eventQueue, eventQueueExternal);
    std::shared_ptr<ScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    EXPECT_TRUE(screenEntity);
    screenEntity->registerStateChangeListener(ScreenState::ACTIVATE, &EventListener::activated,
                                              eventListener);
    screenEntity->activate();
    EXPECT_EQ(eventListener->getCallCounterActivate(), 1);
    EXPECT_EQ(eventListener->getCallCounterDeactivate(), 0);
}

TEST(libStartupHMI, deactivateNoStateChangeListeners)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<EventListener> eventListener =
        std::make_shared<EventListener>(eventQueue, eventQueueExternal);
    std::shared_ptr<ScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    EXPECT_TRUE(screenEntity);
    screenEntity->activate();
    screenEntity->deactivate();
    EXPECT_EQ(eventListener->getCallCounterActivate(), 0);
    EXPECT_EQ(eventListener->getCallCounterDeactivate(), 0);
}

TEST(libStartupHMI, deactivateWithStateChangeListener)
{
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<EventListener> eventListener =
        std::make_shared<EventListener>(eventQueue, eventQueueExternal);
    std::shared_ptr<ScreenEntity> screenEntity = std::make_shared<AnimationScreenEntity>(
        PlatformAndroid, SCREEN_ID_SHUTDOWN_ANIMATION,
        AssetProvider::getInstance().getShutdownAnimationFilePath());
    EXPECT_TRUE(screenEntity);
    screenEntity->registerStateChangeListener(ScreenState::DEACTIVATE, &EventListener::deactivated,
                                              eventListener);
    screenEntity->activate();
    screenEntity->deactivate();
    EXPECT_EQ(eventListener->getCallCounterActivate(), 0);
    EXPECT_EQ(eventListener->getCallCounterDeactivate(), 1);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
