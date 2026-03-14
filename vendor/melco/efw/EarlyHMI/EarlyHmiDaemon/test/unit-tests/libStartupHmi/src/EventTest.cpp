/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExitEvent.h"
#include "app_consts.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

TEST(libStartupHMI_EventQueue, testEventToString)
{
    const std::string eventName("Undefined Event...");
    std::shared_ptr<Event> event = Event::create<Event>();

    ASSERT_EQ(event->toString(), eventName);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
