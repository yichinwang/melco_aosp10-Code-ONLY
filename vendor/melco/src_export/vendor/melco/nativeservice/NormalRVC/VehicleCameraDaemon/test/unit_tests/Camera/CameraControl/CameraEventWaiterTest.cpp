/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Camera/CameraControl/CameraEventWaiter.h"

#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;
const auto PAUSE{5ms};

class CameraEventWaiterTest : public ::testing::Test {
protected:
    const ECameraEvent mTargetEvent{ECameraEvent::ECameraStarted};
    const ECameraEvent mResetEvent{ECameraEvent::ECameraStopped};
    const ECameraEvent mWrongEvent{ECameraEvent::ECameraActivated};

    CameraEventWaiter mWaiter{mTargetEvent, mResetEvent, "Context"};
};

TEST_F(CameraEventWaiterTest, execute_empty_func) { EXPECT_FALSE(mWaiter.execute({})); }

TEST_F(CameraEventWaiterTest, execute_func_fails)
{
    EXPECT_FALSE(mWaiter.execute([] { return false; }));
}

TEST_F(CameraEventWaiterTest, DISABLED_execute_timeout_no_event_triggered)
{
    EXPECT_FALSE(mWaiter.execute([] { return true; }));
}

TEST_F(CameraEventWaiterTest, execute_event_already_triggered)
{
    mWaiter.signal(mTargetEvent);
    EXPECT_TRUE(mWaiter.execute([] { return true; }));
}

TEST_F(CameraEventWaiterTest, DISABLED_execute_successful_wait_for_event)
{
    std::thread t{[this] {
        std::this_thread::sleep_for(PAUSE);
        mWaiter.signal(mTargetEvent);
    }};
    EXPECT_TRUE(mWaiter.execute([] { return true; }));
    t.join();
}

TEST_F(CameraEventWaiterTest, DISABLED_signal_wrong_event)
{
    std::thread t{[this] {
        std::this_thread::sleep_for(PAUSE);
        mWaiter.signal(mWrongEvent);
    }};
    EXPECT_FALSE(mWaiter.execute([] { return true; }));
    t.join();
}

TEST_F(CameraEventWaiterTest, DISABLED_signal_reset_event)
{
    mWaiter.signal(mTargetEvent);
    mWaiter.signal(mResetEvent);

    EXPECT_FALSE(mWaiter.execute([] { return true; }));
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
