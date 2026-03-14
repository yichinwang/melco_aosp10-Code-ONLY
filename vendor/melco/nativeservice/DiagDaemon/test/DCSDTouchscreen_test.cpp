/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DCSDTouchscreenLockEvent.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

namespace common = com::mitsubishielectric::ahu::common;

class DCSDTouchscreenLockEventTest : public ::testing::Test {
protected:
    DCSDTouchscreenLockEvent mEvent;

    DCSDTouchscreenLockEventTest()
        : mEvent("DCSDTouchscreenLockEventTest")
    {
    }

    void eventSetup() { mEvent.eventSetup(); }
    void getCurrentState() { mEvent.getCurrentState(); }
};

TEST_F(DCSDTouchscreenLockEventTest, DCSDTouchscreenLock_getCurrentState_test)
{
    getCurrentState();
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
