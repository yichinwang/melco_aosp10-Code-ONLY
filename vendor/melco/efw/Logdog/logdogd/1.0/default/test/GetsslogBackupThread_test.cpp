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

#include "GetsslogBackupThread.h"

#include "fcntl_mock.h"
#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::GetsslogBackupThread;

/* *********************** Fcntl mock *************************************** */

uint8_t fcntl_open_fail = 1;

int mock_fcntl_open(const char* pathname, int flags, ...)
{
    if (!fcntl_open_fail)
    {
        return 1;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* ************************* Stdio mock ************************************* */

uint8_t stdio_fclose_fail = 1;

int mock_stdio_fclose(FILE* stream)
{
    if (!stdio_fclose_fail)
    {
        return 0;
    }
    else
    {
        return std::char_traits<char>::eof();
    }
}

uint8_t stdio_fwrite_fail = 1;

size_t mock_stdio_fwrite(const void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fwrite_fail)
    {
        return 1;
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_fdopen_fail = 1;
FILE stdio_fdopen_file_obj;

FILE* mock_stdio_fdopen(int fd, const char* mode)
{
    if (!stdio_fdopen_fail)
    {
        return &stdio_fdopen_file_obj;
    }
    else
    {
        return nullptr;
    }
}

/* ************************************************************************** */

GetsslogBackupThread* sslog_thread_obj = nullptr;

class GetsslogBackupThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        fcntl_mock_open_set(&mock_fcntl_open);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fdopen_set(&mock_stdio_fdopen);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
    }

    void TearDown() override
    {
        // revert system functions to default
        fcntl_mock_open_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fdopen_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
    }
};

TEST_F(GetsslogBackupThreadTest, initializeAndStartThread)
{
    std::cerr << "GetsslogBackupThreadTest_0" << std::endl;
    sslog_thread_obj = new GetsslogBackupThread();

    sslog_thread_obj->setCommandPid("pid");
    sslog_thread_obj->threadStart();
    sleep(1);

    fcntl_open_fail = 0;
    sslog_thread_obj->setCommandPid("pid");
    sslog_thread_obj->setResultToCommand("result");
    sslog_thread_obj->threadRestart();
    sleep(1);

    stdio_fdopen_fail = 0;
    sslog_thread_obj->setCommandPid("pid");
    sslog_thread_obj->setResultToCommand("result");
    sslog_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(GetsslogBackupThreadTest, returnResultToCommand)
{
    std::string commandPid = "pid";
    std::string resultToCommand = "result";

    fcntl_open_fail = 1;
    stdio_fdopen_fail = 1;
    stdio_fwrite_fail = 1;
    stdio_fclose_fail = 1;
    sslog_thread_obj->returnResultToCommand(commandPid, resultToCommand);

    fcntl_open_fail = 0;
    stdio_fdopen_fail = 1;
    stdio_fwrite_fail = 1;
    stdio_fclose_fail = 1;
    sslog_thread_obj->returnResultToCommand(commandPid, resultToCommand);

    fcntl_open_fail = 0;
    stdio_fdopen_fail = 0;
    stdio_fwrite_fail = 1;
    stdio_fclose_fail = 1;
    sslog_thread_obj->returnResultToCommand(commandPid, resultToCommand);

    fcntl_open_fail = 0;
    stdio_fdopen_fail = 0;
    stdio_fwrite_fail = 0;
    stdio_fclose_fail = 1;
    sslog_thread_obj->returnResultToCommand(commandPid, resultToCommand);

    fcntl_open_fail = 0;
    stdio_fdopen_fail = 0;
    stdio_fwrite_fail = 0;
    stdio_fclose_fail = 0;
    sslog_thread_obj->returnResultToCommand(commandPid, resultToCommand);
}

TEST_F(GetsslogBackupThreadTest, stopAndDeleteThread)
{
    sslog_thread_obj->threadAbort();
    sslog_thread_obj->threadJoin();
    delete sslog_thread_obj;
    std::cerr << "GetsslogBackupThreadTest_1" << std::endl;
}

} // namespace
