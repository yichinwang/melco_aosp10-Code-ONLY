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

TEST(libStartupHMI_EventQueue, testExitEventToString)
{
    const char* exitEventName = "ExitEvent";
    std::shared_ptr<ExitEvent> event = Event::create<ExitEvent>();

    ASSERT_EQ(strcmp(event->toString(), exitEventName), 0);
}

}  // namespace lib

}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
