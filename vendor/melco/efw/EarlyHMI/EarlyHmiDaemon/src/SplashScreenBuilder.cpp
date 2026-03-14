/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SplashScreenBuilder.h"
#include "AnimationScreenEntity.h"
#include "EarlyHMIDaemonLog.h"
#include "EventQueue.h"
#include "ExitEvent.h"
#include "TransitionalEvent.h"
#include "app_consts.h"

#include <queue>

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
 * @defgroup SplashScreen Splash screen
 * @ingroup EarlyHMIDaemon
 */

/**
 * @ingroup SplashScreen
 */
// LCOV_EXCL_START
class SplashEventHandler {
    // LCOV_EXCL_STOP
private:
    /**
     * lib::EventQueue for events from ISMDaemonConnector
     */
    std::shared_ptr<EventQueue> m_eventQueueExternal;
    std::shared_ptr<AnimationScreenEntity> m_screenEntity;

public:
    SplashEventHandler(std::shared_ptr<EventQueue> eventQueue,
                       std::shared_ptr<AnimationScreenEntity> screenEntity)
        : m_eventQueueExternal(std::move(eventQueue))
        , m_screenEntity(screenEntity)
    {
    }

    /**
     * Screen shown timeout
     */
    void animationFinished()
    {
        m_screenEntity->setSuspendedState(true);
        m_eventQueueExternal->postEvent(
            Event::create<ExternalEvent>(appconsts::EVENT_ID_SPLASH_SCREEN_DISPLAY_END));
    }
};

/**
 * @return ID of this screen
 */
uint32_t SplashScreenBuilder::getId() { return appconsts::SCREEN_ID_SPLASH; }

/**
 * Build ScreenEntity for Splash Screen
 * @param platform type of platform
 * @param eventQueue lib::EventQueue for events from ISMDaemonConnector
 * @param eventQueueExternal lib::EventQueue for events to ISMDaemonConnector
 * @return ScreenEntity for Splash Screen
 */
std::shared_ptr<ScreenEntity> SplashScreenBuilder::build(
    PlatformType_t platform,
    std::shared_ptr<EventQueue> eventQueue,
    std::shared_ptr<EventQueue> eventQueueExternal)
{
    (void)eventQueue;

    std::shared_ptr<AnimationScreenEntity> screen = std::make_shared<AnimationScreenEntity>(
        platform, getId(), AssetProvider::getInstance().getSplashFilePath());
    auto eventHandler = std::make_shared<SplashEventHandler>(eventQueueExternal, screen);
    screen->registerAnimationFinListener(&SplashEventHandler::animationFinished, eventHandler);

    return screen;
}

// LCOV_EXCL_START
}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
