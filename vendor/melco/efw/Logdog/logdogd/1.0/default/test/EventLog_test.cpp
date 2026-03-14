/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "EventLog.h"
#include "logdogdDefine.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::EventLog;

class EventLogTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
    }
    void TearDown() override
    {
    }
};

TEST_F(EventLogTest, test)
{
    std::cerr << "EventLogTest_0" << std::endl;
    EventLog* eventLog = new EventLog();
    eventLog->isEventLog();
    std::cerr << "EventLogTest_1" << std::endl;
}
} // namespace
