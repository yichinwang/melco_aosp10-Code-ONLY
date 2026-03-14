/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#ifdef protected
#undef protected
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public
#define protected public

#include "unistd_mock.h"

#include "exlogger/SnapshotLogExLoggerClientSocketThread.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::
    SnapshotLogExLoggerClientSocketThread;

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

SnapshotLogExLoggerClientSocketThread* obj = nullptr;

class SnapshotLogExLoggerClientSocketThreadTest : public ::testing::Test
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

TEST_F(SnapshotLogExLoggerClientSocketThreadTest, test)
{
    std::cerr << "SnapshotLogExLoggerClientSocketThreadTest_0" << std::endl;

    obj = new SnapshotLogExLoggerClientSocketThread();

    obj->notifyExternalLoggerConnectedChange(true);
    obj->notifyExternalLoggerConnectedChange(false);
}

char buff[1024];

TEST_F(SnapshotLogExLoggerClientSocketThreadTest, sendDataMaker)
{
    unistd_read_fail = 0;
    unistd_read_buf = buff;
    unistd_read_buf_size = sizeof(buff);
    std::string filefullPath = "test";
    obj->sendDataMaker(filefullPath);
}

TEST_F(SnapshotLogExLoggerClientSocketThreadTest, externalLoggerWaitingForReconnection)
{
    obj->externalLoggerWaitingForReconnection();

    delete obj;

    std::cerr << "SnapshotLogExLoggerClientSocketThreadTest_1" << std::endl;
}
} // namespace
