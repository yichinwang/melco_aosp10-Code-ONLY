/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TransitionalEvent.h"
#include "app_consts.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_BLACK;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_DISCLAIMER;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SHUTDOWN_ANIMATION;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SIMPLE_HMI;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SPLASH;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_STARTUP_ANIMATION;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_TRANSPARENT;

TEST(libStartupHMI_EventQueue, TransitionalEventDestructor)
{
    TransitionalEvent* event = new TransitionalEvent(0);
    delete event;
}

TEST(libStartupHMI_EventQueue, testTransitionalEventToString)
{
    const char* eventShowStartup = "SHOW STARTUP_ANIMATION";
    const char* eventShowSplash = "SHOW SPLASH";
    const char* eventShowDisclaimer = "SHOW DISCLAIMER";
    const char* eventShowShutdown = "SHOW SHUTDOWN_ANIMATION";
    const char* eventShowSimpleHmi = "SHOW SIMPLE_HMI";
    const char* eventShowBlackScreen = "SHOW BLACK SCREEN";
    const char* eventShowTransparent = "SHOW TRANSPARENT SCREEN";
    const char* eventShowDisclaimerWithAccept = "SHOW DISCLAIMER_WITH_ACCEPT";
    const char* eventUnknown = "Unknown Event";
    int unknownEvent = 9;
    std::shared_ptr<TransitionalEvent> event =
        Event::create<TransitionalEvent>(SCREEN_ID_STARTUP_ANIMATION);
    ASSERT_EQ(strcmp(event->toString(), eventShowStartup), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_SPLASH);
    ASSERT_EQ(strcmp(event->toString(), eventShowSplash), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_DISCLAIMER);
    ASSERT_EQ(strcmp(event->toString(), eventShowDisclaimer), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_SHUTDOWN_ANIMATION);
    ASSERT_EQ(strcmp(event->toString(), eventShowShutdown), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_SIMPLE_HMI);
    ASSERT_EQ(strcmp(event->toString(), eventShowSimpleHmi), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_BLACK);
    ASSERT_EQ(strcmp(event->toString(), eventShowBlackScreen), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_TRANSPARENT);
    ASSERT_EQ(strcmp(event->toString(), eventShowTransparent), 0);

    event = Event::create<TransitionalEvent>(SCREEN_ID_DISCLAIMER_WITH_ACCEPT);
    ASSERT_EQ(strcmp(event->toString(), eventShowDisclaimerWithAccept), 0);

    event = Event::create<TransitionalEvent>(unknownEvent);
    ASSERT_EQ(strcmp(event->toString(), eventUnknown), 0);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
