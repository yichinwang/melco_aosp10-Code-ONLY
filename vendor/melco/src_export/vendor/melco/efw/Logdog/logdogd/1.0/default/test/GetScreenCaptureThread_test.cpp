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

#include "GetScreenCaptureThread.h"

#include "fcntl_mock.h"
#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::GetScreenCaptureThread;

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

size_t
mock_stdio_fwrite(const void* ptr, size_t size, size_t count, FILE* stream)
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

uint8_t stdio_fopen_fail = 1;
FILE stdio_fopen_file_obj;

FILE* mock_stdio_fopen(const char* filename, const char* mode)
{
    if (!stdio_fopen_fail)
    {
        return &stdio_fopen_file_obj;
    }
    else
    {
        return nullptr;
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

uint8_t stdio_fread_fail = 1;
uint8_t stdio_fread_count = 0;
char* stdio_fread_buff = nullptr;
uint8_t stdio_fread_buff_size = 0;


size_t mock_stdio_fread(void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fread_fail)
    {
        if(!stdio_fread_count)
        {
            strncpy((char*)ptr, stdio_fread_buff, stdio_fread_buff_size);
            stdio_fread_count++;
            return stdio_fread_buff_size;
        }
        else
        {
            return 0;
        }
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_feof_fail = 1;
int mock_stdio_feof(FILE* stream)
{
    if (!stdio_feof_fail)
    {
        return 1;
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_ferror_fail = 1;
int mock_stdio_ferror(FILE* stream)
{
    if (!stdio_ferror_fail)
    {
        return 1;
    }
    else
    {
        return 0;
    }
}

/* ************************************************************************** */

GetScreenCaptureThread* sc_thread_obj = nullptr;

class GetScreenCaptureThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        fcntl_mock_open_set(&mock_fcntl_open);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fdopen_set(&mock_stdio_fdopen);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_fread_set(&mock_stdio_fread);
        stdio_mock_feof_set(&mock_stdio_feof);
        stdio_mock_ferror_set(&mock_stdio_ferror);
    }

    void TearDown() override
    {
        // revert system functions to default
        fcntl_mock_open_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fdopen_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_fread_set(nullptr);
        stdio_mock_feof_set(nullptr);
        stdio_mock_ferror_set(nullptr);
    }
};

TEST_F(GetScreenCaptureThreadTest, initializeAndStartThread)
{
    std::cerr << "GetScreenCaptureThreadTest_0" << std::endl;
    sc_thread_obj = new GetScreenCaptureThread();

    sc_thread_obj->threadStart();
    sleep(1);

    fcntl_open_fail = 1;
    stdio_fopen_fail = 1;
    sc_thread_obj->setResultToCommand("error");
    sc_thread_obj->threadRestart();
    sleep(1);

    fcntl_open_fail = 0;
// CRASH
//    stdio_fopen_fail = 0;
    sc_thread_obj->setResultToCommand("result");
    sc_thread_obj->threadRestart();
    sleep(1);
    stdio_fopen_fail = 1;
}

TEST_F(GetScreenCaptureThreadTest, returnResult_private)
{
    std::string commandPid1 = "error";
    std::string commandPid2 = "result";

    fcntl_open_fail = 1;
    stdio_fdopen_fail = 1;
    stdio_fwrite_fail = 1;
    stdio_fclose_fail = 1;
    sc_thread_obj->returnResult(commandPid1);
    sc_thread_obj->returnResult(commandPid2);

    fcntl_open_fail = 0;
    stdio_fdopen_fail = 1;
    stdio_fwrite_fail = 1;
    stdio_fclose_fail = 0;
    sc_thread_obj->returnResult(commandPid1);
    sc_thread_obj->returnResult(commandPid2);

    fcntl_open_fail = 0;
    stdio_fdopen_fail = 0;
    stdio_fwrite_fail = 0;
    stdio_fclose_fail = 0;
    sc_thread_obj->returnResult(commandPid1);
    sc_thread_obj->returnResult(commandPid2);
    stdio_fdopen_fail = 1;
    stdio_fwrite_fail = 1;
    stdio_fclose_fail = 1;
}

TEST_F(GetScreenCaptureThreadTest, commandRead_private)
{
    char cmdBuff[mitsubishielectric::ahu::logdogdaemon::LDD_GETSCREENCAPTURE_CMDBUFF_MAXSIZE+1];
   
    stdio_fread_buff = "result";
    stdio_fread_buff_size = 6;

    stdio_fread_fail = 1;
    stdio_fread_count = 0;
    stdio_feof_fail = 0;
    stdio_ferror_fail = 1;
    sc_thread_obj->commandRead(&stdio_fdopen_file_obj, cmdBuff);

    stdio_fread_fail = 0;
    stdio_fread_count = 0;
    stdio_feof_fail = 1;
    stdio_ferror_fail = 0;
    sc_thread_obj->commandRead(&stdio_fdopen_file_obj, cmdBuff);
}

TEST_F(GetScreenCaptureThreadTest, commandCheck_private)
{
    std::string cmd = "result";
    sc_thread_obj->commandCheck(cmd);
}

TEST_F(GetScreenCaptureThreadTest, stopAndDeleteThread)
{
    sc_thread_obj->threadAbort();
    sc_thread_obj->threadJoin();
    delete sc_thread_obj;
    std::cerr << "GetScreenCaptureThreadTest_1" << std::endl;
}

} // namespace
