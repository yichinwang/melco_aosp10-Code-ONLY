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

#include "LogdogSerialLogWriteThread.h"

#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogdogSerialLogWriteThread;

/* ************************* Stdio mock ************************************* */

extern "C" FILE* __real_popen(const char *command, const char *type);
uint8_t stdio_popen_fail = 1;
FILE stdio_popen_file;

FILE* mock_stdio_popen(const char *command, const char *type)
{
    if (!stdio_popen_fail)
    {
        return &stdio_popen_file;
    }
    else
    {
        return __real_popen(command, type);
    }
}

extern "C" int __real_pclose(FILE *stream);
uint8_t stdio_pclose_fail = 1;

int mock_stdio_pclose(FILE *stream)
{
    if (!stdio_pclose_fail)
    {
        return __real_pclose(stream);
    }
    else
    {
        return -1;
    }
}

uint8_t stdio_fgets_fail = 1;
std::string stdio_fgets_cpulog_str;
size_t stdio_fgets_cpulog_count = 3;
size_t stdio_fgets_cpulog_internal = stdio_fgets_cpulog_count;

char* mock_stdio_fgets(char *str, int num, FILE *stream)
{
    if (!stdio_fgets_fail)
    {
        if (stdio_fgets_cpulog_internal > 0)
        {
            --stdio_fgets_cpulog_internal;

            memcpy(str, stdio_fgets_cpulog_str.c_str(),
                stdio_fgets_cpulog_str.size());
            str[stdio_fgets_cpulog_str.size()] = '\0';

            return str;
        }
        else
        {
            stdio_fgets_cpulog_internal = stdio_fgets_cpulog_count;
            return nullptr;
        }
    }
    else
    {
        return nullptr;
    }
}

/* ************************************************************************** */

LogdogSerialLogWriteThread* obj = nullptr;

stdio_mock_popen_t stdio_popen_prev;
stdio_mock_pclose_t stdio_pclose_prev;

class LogdogSerialLogWriteThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fgets_set(&mock_stdio_fgets);
        stdio_popen_prev = stdio_mock_popen_set(&mock_stdio_popen);
        stdio_pclose_prev = stdio_mock_pclose_set(&mock_stdio_pclose);

        // create thread object for the first call
        if (obj == nullptr)
        {
            obj = new LogdogSerialLogWriteThread();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fgets_set(nullptr);
        stdio_mock_popen_set(stdio_popen_prev);
        stdio_mock_pclose_set(stdio_pclose_prev);
    }
};

TEST_F(LogdogSerialLogWriteThreadTest, test)
{
    std::cerr << "LogdogSerialLogWriteThreadTest_0" << std::endl;
    obj->initialize();

    obj->threadStart();
    sleep(31);

    std::string str("cpu Sta tus 444 aaa KMG123.123N\0 ccc ddd eee fff gggg");

    stdio_popen_fail = 0;
    stdio_fgets_fail = 0;
    stdio_fgets_cpulog_count = 4;
    stdio_fgets_cpulog_str = str;


    obj->threadRestart();
    sleep(31);

    stdio_fgets_cpulog_count++;

    obj->threadRestart();
    sleep(31);

    stdio_fgets_cpulog_count += 2;

    obj->threadRestart();
    sleep(31);

    obj->threadRestart();
    sleep(31);
}

TEST_F(LogdogSerialLogWriteThreadTest, stopAndDeleteThread)
{
    obj->threadAbort();
    obj->threadJoin();
    delete obj;
    std::cerr << "LogdogSerialLogWriteThreadTest_1" << std::endl;
}

} // namespace
