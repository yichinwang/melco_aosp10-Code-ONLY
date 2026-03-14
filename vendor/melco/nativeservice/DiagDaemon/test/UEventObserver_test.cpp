/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "uEvent/UEventObserver.h"
#include "../diagdaemonMock/hardware_legacy/uevent.h"
#include "TestFlags.h"
#include "gtest/gtest.h"
#include "uEvent/UEventObserverUtility.h"
#include <thread>
using namespace com::mitsubishielectric::ahu::diagdaemon;

namespace flags = com::mitsubishielectric::ahu::testflags;

class UEventObserverTest : public ::testing::Test {
protected:
    void SetUp() override { observer = &UEventObserver::getInstance(); }

    std::string getMessage() { return observer->getMessage(); }
    void startEventWait() { observer->startEventWait(); }

    UEventObserver* observer;
};

class UEventObserverUtilityTest : public ::testing::Test {
protected:
    bool matchEvent(const std::string& message) { return utility.matchEvent(message); }
    void onEventUtility(std::mutex& mutex, std::string& message, std::condition_variable& conVar)
    {
        utility.onEventUtility(mutex, message, conVar);
    }
    int initEvent() { return utility.initEvent(); }

    UEventObserverUtility utility;
};

TEST(UEvent, MRL_3574_UT_001)
{
    UEventObserver* observer = &UEventObserver::getInstance();
    ASSERT_NE(observer, nullptr);

    observer->startEventWait();
    std::this_thread::sleep_for(std::chrono::seconds(1));
    observer->stop();
    EXPECT_TRUE(flags::get_uevent_testflag());
}

TEST_F(UEventObserverTest, MRL_3574_UT_002) { getMessage(); }

TEST_F(UEventObserverTest, MRL_3574_UT_003)
{
    startEventWait();
    std::this_thread::sleep_for(std::chrono::seconds(1));
    observer->stop();
}

TEST_F(UEventObserverTest, MRL_3574_UT_004)
{
    startEventWait();
    std::this_thread::sleep_for(std::chrono::seconds(1));
    observer->stop();
}

TEST_F(UEventObserverUtilityTest, MRL_3574_UT_005)
{
    ASSERT_TRUE(matchEvent("/devices/platform/soc/88c000.i2c/i2c-3/3-004b"));
    ASSERT_TRUE(matchEvent("/devices/platform/soc/a600000.ssusb"));
    ASSERT_FALSE(matchEvent("/devices/platform/dabr_udc.0"));
    ASSERT_FALSE(matchEvent("test"));
}

TEST_F(UEventObserverUtilityTest, MRL_3574_UT_006)
{
    auto observer = &UEventObserver::getInstance();
    // initEvent();
    std::string test_str;
    onEventUtility(observer->getMutex(), test_str, observer->getConVar());
    // initEvent();
    onEventUtility(observer->getMutex(), test_str, observer->getConVar());
}
