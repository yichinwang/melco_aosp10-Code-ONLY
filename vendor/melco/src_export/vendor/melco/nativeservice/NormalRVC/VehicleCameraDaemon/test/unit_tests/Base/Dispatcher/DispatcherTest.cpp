/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "Base/Dispatcher/Dispatcher.h"

#include <algorithm>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using time_point = std::chrono::time_point<std::chrono::steady_clock>;

using trigger_timepoints = std::vector<time_point>;

const int EXPECTED_DELTA_MICROSECONDS = 2000;

class DispatcherTest : public ::testing::Test {
public:
    time_point start;
    Dispatcher dispatcher;

    std::vector<int> expectedTimeouts;
    trigger_timepoints actualTimepoints;

    void startTimeoutAccurancyTest()
    {
        start = std::chrono::steady_clock::now();

        for (unsigned int i = 0; i < expectedTimeouts.size(); ++i) {
            dispatcher.RunAsync(std::chrono::microseconds{expectedTimeouts[i]}, [this]() {
                actualTimepoints.emplace_back(std::chrono::steady_clock::now());
            });
        }

        auto maxTimeout = *std::max_element(begin(expectedTimeouts), end(expectedTimeouts));

        std::sort(begin(expectedTimeouts), end(expectedTimeouts));

        // wait max timeout time + 1 sec for all timeouts trigger
        std::this_thread::sleep_for(std::chrono::microseconds{maxTimeout + 1000000});

        /**
         * We asserting equality of size because there is no reason
         * to check any accurancy if not all timeouts was triggered
         */
        ASSERT_EQ(expectedTimeouts.size(), actualTimepoints.size());

        int actualDelta = 0;
        int actualTimeout = 0;
        for (unsigned int i = 0; i < actualTimepoints.size(); ++i) {
            actualTimeout =
                std::chrono::duration_cast<std::chrono::microseconds>(actualTimepoints[i] - start)
                    .count();
            actualDelta = abs(expectedTimeouts[i] - actualTimeout);
            EXPECT_GE(EXPECTED_DELTA_MICROSECONDS, actualDelta);
        }
    }

    void checkTimeoutTest()
    {
        dispatcher.RunAsync(std::chrono::microseconds{1},
                            [this]() { dispatcher.RunAsync(std::chrono::microseconds{1}, [] {}); });
    }
};

TEST_F(DispatcherTest, DISABLED_SequentialSetupTimeoutTest)
{
    expectedTimeouts = {
        10000,  // 10 ms
        35000,  // 35 ms
        52000,  // 52 ms
        90000,  // 90 ms
    };

    startTimeoutAccurancyTest();
}

TEST_F(DispatcherTest, DISABLED_RandomSetupTimeoutTest)
{
    expectedTimeouts = {
        52000,  // 52 ms
        10000,  // 10 ms
        90000,  // 90 ms
        35000,  // 35 ms
    };

    startTimeoutAccurancyTest();
}

TEST_F(DispatcherTest, DISABLED_CallTwiceSetupFunctionTest) { checkTimeoutTest(); }

TEST_F(DispatcherTest, QuickDestructionDeadlockTest)
{
    dispatcher.RunAsync(std::chrono::microseconds{0}, [] {});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
