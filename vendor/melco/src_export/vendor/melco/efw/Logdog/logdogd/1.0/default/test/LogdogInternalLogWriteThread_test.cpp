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

#include "LogdogInternalLogWriteThread.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogdogInternalLogWriteThread;

LogdogInternalLogWriteThread* obj = nullptr;

class LogdogInternalLogWriteThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (obj == nullptr)
        {
            obj = new LogdogInternalLogWriteThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            // obj->threadRestart();

            // do not put anything after sleep
            // sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(LogdogInternalLogWriteThreadTest, initializeAndStartThread)
{
    std::cerr << "LogdogInternalLogWriteThreadTest_0" << std::endl;
    obj->initialize();

    // obj->threadStart();
    // sleep(1);
}

TEST_F(LogdogInternalLogWriteThreadTest, logDataRead)
{
    // obj->logDataRead(0);
}

TEST_F(LogdogInternalLogWriteThreadTest, stopAndDeleteThread)
{
    // obj->threadAbort();
    // obj->threadJoin();
    obj->terminate();
    delete obj;
    std::cerr << "LogdogInternalLogWriteThreadTest_1" << std::endl;
}

} // namespace
