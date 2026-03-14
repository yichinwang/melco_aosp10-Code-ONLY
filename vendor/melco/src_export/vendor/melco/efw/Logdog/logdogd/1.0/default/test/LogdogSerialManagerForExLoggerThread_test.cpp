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

#include "exlogger/LogdogSerialExLoggerClientSocketThread.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::
    LogdogSerialManagerForExLoggerThread;

LogdogSerialManagerForExLoggerThread* obj = nullptr;

class LogdogSerialManagerForExLoggerThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(LogdogSerialManagerForExLoggerThreadTest, test)
{
    std::cerr << "LogdogSerialManagerForExLoggerThreadTest_0" << std::endl;

    obj = new LogdogSerialManagerForExLoggerThread(0);

    obj->setTransferEnabled(false);
    obj->threadStart();
    obj->setTransferEnabled(true);
    obj->threadStart();
    sleep(1);

    obj->threadAbort();
    obj->threadJoin();
    delete obj;

    obj = new LogdogSerialManagerForExLoggerThread(-1);

    obj->setTransferEnabled(false);
    obj->threadStart();
    obj->setTransferEnabled(true);
    obj->threadStart();
    sleep(1);

    obj->threadAbort();
    obj->threadJoin();
    delete obj;

    std::cerr << "LogdogSerialManagerForExLoggerThreadTest_1" << std::endl;
}

} // namespace
