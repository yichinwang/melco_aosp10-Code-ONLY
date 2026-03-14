/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Timer.h"
#include "Executors.h"

#include "mock/mock_IExecutor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <condition_variable>
#include <mutex>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::Invoke;
using ::testing::InvokeWithoutArgs;
using ::testing::MockFunction;
using ::testing::NiceMock;
using ::testing::Test;

class TimerTest : public Test {
public:
    TimerTest()
        : mTimer{mMockExecutor}
    {
        mTimer.initialize([] {});
    }

protected:
    NiceMock<common::mock_IExecutor> mMockExecutor;

    Timer mTimer;
};

TEST_F(TimerTest, start)
{
    using namespace std::chrono_literals;

    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mTimer.start(10s);
}

TEST_F(TimerTest, startCheckOnTimeoutFunctionCalled)
{
    using namespace std::chrono_literals;

    common::SameThreadExecutor executor;
    Timer timer(executor);

    MockFunction<void()> mockOnTimeout;
    EXPECT_CALL(mockOnTimeout, Call()).Times(1);

    timer.initialize(mockOnTimeout.AsStdFunction());
    timer.start(0s);
}

TEST_F(TimerTest, startStopCheckOnTimeoutFunctionNotCalled)
{
    using namespace std::chrono_literals;

    bool canResume = false;
    std::condition_variable cv;
    std::mutex cv_m;

    common::SingleThreadExecutor executor;
    executor.execute([&cv, &cv_m, &canResume]() {
        std::unique_lock ul(cv_m);
        cv.wait(ul, [&canResume]() { return canResume; });
    });

    Timer timer(executor);

    MockFunction<void()> mockOnTimeout;
    EXPECT_CALL(mockOnTimeout, Call()).Times(0);

    timer.initialize(mockOnTimeout.AsStdFunction());
    timer.start(0s);
    timer.stop();

    {
        std::lock_guard lk(cv_m);
        canResume = true;
    }
    cv.notify_one();

    auto f = executor.execute([]() {});
    f.wait();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
