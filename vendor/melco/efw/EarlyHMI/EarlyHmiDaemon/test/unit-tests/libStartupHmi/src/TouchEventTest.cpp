/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchEvent.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

TEST(libStartupHMI_EventQueue, testTouchEventToString)
{
    const char* touchEventPress = "TouchEvent Action(Press), Pos(534, 482), Time(0)";
    const char* touchEventRelease = "TouchEvent Action(Release), Pos(534, 482), Time(0)";
    const char* touchEventUnknown = "TouchEvent Action(Unknown), Pos(534, 482), Time(0)";

    std::shared_ptr<TouchEvent> touchEvent =
        Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 534, 482, 0);
    EXPECT_EQ(strcmp(touchEvent->toString(), touchEventPress), 0);

    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 534, 482, 0);
    EXPECT_EQ(strcmp(touchEvent->toString(), touchEventRelease), 0);

    touchEvent = Event::create<TouchEvent>((TouchEvent::Action)3, 534, 482, 0);
    EXPECT_EQ(strcmp(touchEvent->toString(), touchEventUnknown), 0);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
