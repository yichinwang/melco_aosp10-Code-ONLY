/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Base/Synchronizer.h"

#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

namespace {
const auto TIMEOUT{10ms};
const auto TEST_CONTEXT{"test"};

const int EXPECTED_VALUE{42};
const int NOT_EXPECTED_VALUE{0};

const auto SUCCESS_REQUEST{[] { return true; }};
const auto FAIL_REQUEST{[] { return false; }};
const auto RESPONSE_CHECK{[](const int& value) { return value == EXPECTED_VALUE; }};

const auto SUCCESS_DELAY{5ms};
const auto FAIL_DELAY{TIMEOUT * 1.5};
}  // namespace

TEST(SynchronizerTest, DISABLED_Success)
{
    Synchronizer<int> synchronizer{TIMEOUT, TEST_CONTEXT};

    std::thread t{[&] {
        std::this_thread::sleep_for(SUCCESS_DELAY);
        EXPECT_TRUE(synchronizer.notifyResult(EXPECTED_VALUE));
    }};
    EXPECT_TRUE(synchronizer.runTask(SUCCESS_REQUEST, RESPONSE_CHECK));

    t.join();
}

TEST(SynchronizerTest, DISABLED_Success_DoubleResponse)
{
    Synchronizer<int> synchronizer{TIMEOUT, TEST_CONTEXT};

    std::thread t{[&] {
        std::this_thread::sleep_for(SUCCESS_DELAY);
        EXPECT_TRUE(synchronizer.notifyResult(EXPECTED_VALUE));
        std::this_thread::sleep_for(SUCCESS_DELAY);
        EXPECT_FALSE(synchronizer.notifyResult(EXPECTED_VALUE));
    }};
    EXPECT_TRUE(synchronizer.runTask(SUCCESS_REQUEST, RESPONSE_CHECK));

    t.join();
}

TEST(SynchronizerTest, DISABLED_Fail_WrongRequest)
{
    Synchronizer<int> synchronizer{TIMEOUT, TEST_CONTEXT};

    std::thread t{[&] {
        std::this_thread::sleep_for(SUCCESS_DELAY);
        EXPECT_FALSE(synchronizer.notifyResult(EXPECTED_VALUE));
    }};
    EXPECT_FALSE(synchronizer.runTask(FAIL_REQUEST, RESPONSE_CHECK));

    t.join();
}

TEST(SynchronizerTest, DISABLED_Fail_WrongResponse)
{
    Synchronizer<int> synchronizer{TIMEOUT, TEST_CONTEXT};

    std::thread t{[&] {
        std::this_thread::sleep_for(SUCCESS_DELAY);
        EXPECT_FALSE(synchronizer.notifyResult(NOT_EXPECTED_VALUE));
    }};
    EXPECT_FALSE(synchronizer.runTask(SUCCESS_REQUEST, RESPONSE_CHECK));

    t.join();
}

TEST(SynchronizerTest, DISABLED_Fail_NoResponse)
{
    Synchronizer<int> synchronizer{TIMEOUT, TEST_CONTEXT};

    EXPECT_FALSE(synchronizer.runTask(SUCCESS_REQUEST, RESPONSE_CHECK));
}

TEST(SynchronizerTest, DISABLED_Fail_LateResponse)
{
    Synchronizer<int> synchronizer{TIMEOUT, TEST_CONTEXT};

    std::thread t{[&] {
        std::this_thread::sleep_for(FAIL_DELAY);
        EXPECT_FALSE(synchronizer.notifyResult(EXPECTED_VALUE));
    }};
    EXPECT_FALSE(synchronizer.runTask(SUCCESS_REQUEST, RESPONSE_CHECK));

    t.join();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
