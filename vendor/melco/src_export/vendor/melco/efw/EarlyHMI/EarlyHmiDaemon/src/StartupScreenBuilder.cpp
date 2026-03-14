/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupScreenBuilder.h"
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
using com::mitsubishielectric::ahu::earlyhmi::lib::TransitionalEvent;

/**
 * @defgroup StartupScreen Startup screen
 * @ingroup EarlyHMIDaemon
 */

/**
 * @ingroup StartupScreen
 */
class StartupAnimationEventListener {
private:
    /**
     * lib::EventQueue for events from ISMDaemonConnector
     */
    std::shared_ptr<EventQueue> m_eventQueue;

public:
    StartupAnimationEventListener(std::shared_ptr<EventQueue> eventQueue)
        : m_eventQueue(std::move(eventQueue))
    {
    }
    // LCOV_EXCL_START
    virtual ~StartupAnimationEventListener() {}
    // LCOV_EXCL_STOP
    /**
     * Startup animation finished - show Splash screen
     */
    void animationFinished()
    {
        // Show splash screen after startup animation
        m_eventQueue->postEvent(Event::create<TransitionalEvent>(appconsts::SCREEN_ID_SPLASH));
    }
};

/**
 * @return ID of this screen
 */
uint32_t StartupScreenBuilder::getId() { return appconsts::SCREEN_ID_STARTUP_ANIMATION; }

/**
 * Build ScreenEntity for Startup Screen
 * @param platform type of platform
 * @param eventQueue lib::EventQueue for events from ISMDaemonConnector
 * @param eventQueueExternal lib::EventQueue for events to ISMDaemonConnector
 * @return ScreenEntity for Startup Screen
 */
std::shared_ptr<ScreenEntity> StartupScreenBuilder::build(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<EventQueue> eventQueueExternal)
{
    (void)eventQueueExternal;

    std::shared_ptr<StartupAnimationEventListener> eventListener =
        std::make_shared<StartupAnimationEventListener>(eventQueue);

    std::shared_ptr<AnimationScreenEntity> screen = std::make_shared<AnimationScreenEntity>(
        platform, getId(), AssetProvider::getInstance().getStartupAnimationFilePath());

    screen->registerAnimationFinListener(&StartupAnimationEventListener::animationFinished,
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
