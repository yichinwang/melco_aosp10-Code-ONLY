/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalEvent.h"
#include "app_consts.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::
    EVENT_ID_DISCLAIMER_IS_READY_TO_END;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_DISCLAIMER_SHOW_ACCEPT;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_END_SCREEN;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_HIDE_SCREEN;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_NOTIFY_EARLY_HMI_READY;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_REFRESH;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::
    EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_SPLASH_SCREEN_DISPLAY_END;

TEST(libStartupHMI_EventQueue, testToString)
{
    const char* eventHmiReady = "NOTIFY_EARLY_HMI_READY";
    const char* eventShowAccept = "DISCLAIMER_SHOW_ACCEPT";
    const char* eventReadyToEnd = "DISCLAIMER_IS_READY_TO_END";
    const char* eventSplashEnd = "SPLASH_SCREEN_DISPLAY_END";
    const char* eventShutdownEnd = "SHUTDOWN_SCREEN_DISPLAY_END";
    const char* eventCancelShutdown = "CANCEL_SHUTDOWN_ANIMATION";
    const char* eventEndScreen = "END_SCREEN";
    const char* eventRefresh = "REFRESH";
    const char* eventHideScreen = "HIDE_TOUCH_SCREEN";
    const char* eventUnknown = "Unknown Event";
    int unknownEvent = 10;
    std::shared_ptr<ExternalEvent> event =
        Event::create<ExternalEvent>(EVENT_ID_NOTIFY_EARLY_HMI_READY);
    ASSERT_EQ(strcmp(event->toString(), eventHmiReady), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_DISCLAIMER_SHOW_ACCEPT);
    ASSERT_EQ(strcmp(event->toString(), eventShowAccept), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_DISCLAIMER_IS_READY_TO_END);
    ASSERT_EQ(strcmp(event->toString(), eventReadyToEnd), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_SPLASH_SCREEN_DISPLAY_END);
    ASSERT_EQ(strcmp(event->toString(), eventSplashEnd), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_SHUTDOWN_SCREEN_DISPLAY_END);
    ASSERT_EQ(strcmp(event->toString(), eventShutdownEnd), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_CANCEL_SHUTDOWN_ANIMATION);
    ASSERT_EQ(strcmp(event->toString(), eventCancelShutdown), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_END_SCREEN);
    ASSERT_EQ(strcmp(event->toString(), eventEndScreen), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_REFRESH);
    ASSERT_EQ(strcmp(event->toString(), eventRefresh), 0);

    event = Event::create<ExternalEvent>(EVENT_ID_HIDE_SCREEN);
    ASSERT_EQ(strcmp(event->toString(), eventHideScreen), 0);

    event = Event::create<ExternalEvent>(unknownEvent);
    ASSERT_EQ(strcmp(event->toString(), eventUnknown), 0);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
