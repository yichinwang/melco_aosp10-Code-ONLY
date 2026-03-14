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

#include "GetsslogManagerThread.h"

#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::GetsslogManagerThread;

/* ************************* Stdio mock ************************************* */

uint8_t stdio_fread_fail = 1;
size_t stdio_fread_ret = 1;
char* stdio_fread_buf = nullptr;

size_t mock_stdio_fread(void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fread_fail)
    {
        if (stdio_fread_buf != nullptr)
        {
            strcpy((reinterpret_cast<char*>(ptr)), stdio_fread_buf);
        }

        return stdio_fread_ret;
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
        return 0;
    }
    else
    {
        return -1;
    }
}

uint8_t stdio_ferror_fail = 1;

int mock_stdio_ferror(FILE* stream)
{
    if (!stdio_ferror_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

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

uint8_t stdio_fopen_fail = 1;
FILE stdio_file_obj;

FILE* mock_stdio_fopen(const char* filename, const char* mode)
{
    if (!stdio_fopen_fail)
    {
        return &stdio_file_obj;
    }
    else
    {
        return NULL;
    }
}

/* ************************************************************************** */

GetsslogManagerThread* sslog_thread_obj = nullptr;

class GetsslogManagerThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_feof_set(&mock_stdio_feof);
        stdio_mock_ferror_set(&mock_stdio_ferror);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fread_set(&mock_stdio_fread);

        if (sslog_thread_obj == nullptr)
        {
            sslog_thread_obj = &GetsslogManagerThread::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fclose_set(nullptr);
        stdio_mock_feof_set(nullptr);
        stdio_mock_ferror_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fread_set(nullptr);
    }
};

char buff[16];

TEST_F(GetsslogManagerThreadTest, initializeAndStartThread)
{
    std::cerr << "GetsslogManagerThreadTest_0" << std::endl;

    strcpy(buff, "2500\0");
    stdio_fread_buf = buff;
    sslog_thread_obj->threadStart();
    stdio_fread_buf = nullptr;

    sslog_thread_obj->initialize();

    sslog_thread_obj->threadStart();
    sleep(1);
}

TEST_F(GetsslogManagerThreadTest, threadProc)
{
    stdio_fopen_fail = 0;
    stdio_fread_ret = 5;
    stdio_fread_fail = 0;

    stdio_fread_buf = nullptr;
    sslog_thread_obj->threadRestart();
    sleep(1);

    stdio_fread_buf
        = reinterpret_cast<char*>(malloc(sizeof(char) * stdio_fread_ret));
    strcpy(stdio_fread_buf, "2500\0");

    sslog_thread_obj->threadRestart();
    sleep(1);

    stdio_feof_fail = 0;
    sslog_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(GetsslogManagerThreadTest, setResultToCommand)
{
    sslog_thread_obj->setResultToCommand("resultstr");
}

TEST_F(GetsslogManagerThreadTest, Destructor)
{
    GetsslogManagerThread* wobj = new GetsslogManagerThread();
    delete wobj;
}

TEST_F(GetsslogManagerThreadTest, stopAndDeleteThread)
{
    sslog_thread_obj->threadAbort();
    sslog_thread_obj->threadJoin();
    // delete sslog_thread_obj;
    std::cerr << "GetsslogManagerThreadTest_1" << std::endl;
}

} // namespace
