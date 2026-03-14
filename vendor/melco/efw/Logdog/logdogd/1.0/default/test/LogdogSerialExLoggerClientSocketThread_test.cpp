/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#ifdef proteded
#undef protected
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public
#define protected public

#include "../../test/mock/unistd_mock.h"

#include "exlogger/LogdogSerialExLoggerClientSocketThread.h"



namespace
{

using mitsubishielectric::ahu::logdogdaemon::
    LogdogSerialExLoggerClientSocketThread;

/* ************************* Unistd mock ************************************ */

uint8_t unistd_read_fail = 1;
char* unistd_read_buf = nullptr;
size_t unistd_read_buf_size = 0;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, unistd_read_buf, unistd_read_buf_size);
        return unistd_read_buf_size;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

LogdogSerialExLoggerClientSocketThread* obj = nullptr;

class LogdogSerialExLoggerClientSocketThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        unistd_mock_read_set(&mock_unistd_read);
    }

    void TearDown() override
    {
        // revert system functions to default
        unistd_mock_read_set(nullptr);
    }
};

TEST_F(LogdogSerialExLoggerClientSocketThreadTest, test)
{
    std::cerr << "LogdogSerialExLoggerClientSocketThreadTest_0" << std::endl;

    obj = new LogdogSerialExLoggerClientSocketThread();

    obj->sendExternalLoggerResultWaiting();
    obj->notifyExternalLoggerConnectedChange(true);
    obj->notifyExternalLoggerConnectedChange(false);

//    std::cerr << "LogdogSerialExLoggerClientSocketThreadTest_1" << std::endl;
}

TEST_F(LogdogSerialExLoggerClientSocketThreadTest, sendDataMaker)
{
    unistd_read_fail = 0;
    unistd_read_buf = "ABCDEF";
    unistd_read_buf_size = 6;
    std::string filefullPath = "test";
    obj->sendDataMaker(filefullPath);
    unistd_read_fail = 1;

    obj->threadAbort();
    obj->threadJoin();
    delete obj;
}

TEST_F(LogdogSerialExLoggerClientSocketThreadTest, Destructor)
{
    LogdogSerialExLoggerClientSocketThread* obj2 = new LogdogSerialExLoggerClientSocketThread();
    delete obj2;

    std::cerr << "LogdogSerialExLoggerClientSocketThreadTest_1" << std::endl;
}

} // namespace
