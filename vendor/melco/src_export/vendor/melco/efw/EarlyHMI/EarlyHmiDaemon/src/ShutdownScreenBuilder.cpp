/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownScreenBuilder.h"
#include "AnimationScreenEntity.h"
#include "ComponentList.h"
#include "EventQueue.h"
#include "ExitEvent.h"
#include "TransitionalEvent.h"
#include "app_consts.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using com::mitsubishielectric::ahu::earlyhmi::lib::AnimationScreenEntity;
using com::mitsubishielectric::ahu::earlyhmi::lib::AssetProvider;
using com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using com::mitsubishielectric::ahu::earlyhmi::lib::ExternalEvent;

/**
 * @defgroup ShutdownScreen Shutdown screen
 * @ingroup EarlyHMIDaemon
 */

/**
 * @ingroup ShutdownScreen
 */
class ShutdownAnimationEventListener {
private:
    /**
     * lib::EventQueue for events to ISMDaemonConnector
     */
    std::shared_ptr<EventQueue> m_eventQueueExternal;
    std::shared_ptr<AnimationScreenEntity> m_screenEntity;

public:
    ShutdownAnimationEventListener(std::shared_ptr<EventQueue> eventQueueExternal,
                                   std::shared_ptr<AnimationScreenEntity> screenEntity)
        : m_eventQueueExternal(std::move(eventQueueExternal))
        , m_screenEntity(screenEntity)
    {
    }
    // LCOV_EXCL_START
    virtual ~ShutdownAnimationEventListener() {}
    // LCOV_EXCL_STOP
    /**
     * Shutdown animation finished - send event to ISM daemon
     */
    void animationFinished()
    {
        m_eventQueueExternal->postEvent(
            Event::create<ExternalEvent>(appconsts::EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END));
    }

    /**
     * Cancel and stop shutdown animation
     * @param event lib::ExternalEvent with EVENT_ID_CANCEL_SHUTDOWN_ANIMATION (not used)
     */
    void cancelShutdownAnimation(std::shared_ptr<ExternalEvent> event)
    {
        (void)event;
        m_screenEntity->setSuspendedState(true);
        m_eventQueueExternal->postEvent(
            Event::create<ExternalEvent>(appconsts::EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END));
    }
};

/**
 * @return ID of this screen
 */
uint32_t ShutdownScreenBuilder::getId() { return appconsts::SCREEN_ID_SHUTDOWN_ANIMATION; }

/**
 * Build ScreenEntity for Shutdown Screen
 * @param platform type of platform
 * @param eventQueue lib::EventQueue for events from ISMDaemonConnector
 * @param eventQueueExternal lib::EventQueue for events to ISMDaemonConnector
 * @return ScreenEntity for Shutdown Screen
 */
std::shared_ptr<ScreenEntity> ShutdownScreenBuilder::build(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<EventQueue> eventQueueExternal)
{
    (void)eventQueue;

    std::shared_ptr<AnimationScreenEntity> screen = std::make_shared<AnimationScreenEntity>(
        platform, getId(), AssetProvider::getInstance().getShutdownAnimationFilePath());

    std::shared_ptr<ShutdownAnimationEventListener> eventListener =
        std::make_shared<ShutdownAnimationEventListener>(eventQueueExternal, screen);

    screen->registerAnimationFinListener(&ShutdownAnimationEventListener::animationFinished,
                                         eventListener);

    screen->registerExternalEventListener(appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION,
                                          &ShutdownAnimationEventListener::cancelShutdownAnimation,
                                          eventListener);

    return screen;
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
