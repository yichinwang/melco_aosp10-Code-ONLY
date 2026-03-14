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

#include <vector>

#include "KmsgLogWriteThread.h"

#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::KmsgLogWriteThread;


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
std::string stdio_fgets_dmesglog_str;
size_t stdio_fgets_dmesglog_count = 3;
size_t stdio_fgets_dmesglog_internal = stdio_fgets_dmesglog_count;

char* mock_stdio_fgets(char *str, int num, FILE *stream)
{
    if (!stdio_fgets_fail)
    {
        if (stdio_fgets_dmesglog_internal > 0)
        {
            --stdio_fgets_dmesglog_internal;

            memcpy(str, stdio_fgets_dmesglog_str.c_str(),
                stdio_fgets_dmesglog_str.size());
            str[stdio_fgets_dmesglog_str.size()] = '\0';

            return str;
        }
        else
        {
            stdio_fgets_dmesglog_internal = stdio_fgets_dmesglog_count;
            return nullptr;
        }
    }
    else
    {
        return nullptr;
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

uint8_t stdio_fseek_fail = 1;

int mock_stdio_fseek(FILE* stream, long int offset, int origin)
{
    if (!stdio_fseek_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

uint8_t stdio_fwrite_fail = 1;

std::vector<size_t> stdio_fwrite_ret_arr;
size_t stdio_fwrite_arr_index = 0;

size_t mock_stdio_fwrite(const void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fwrite_fail)
    {
        if (stdio_fwrite_ret_arr.size() != 0)
        {
            stdio_fwrite_arr_index %= stdio_fwrite_ret_arr.size();
            return stdio_fwrite_ret_arr[stdio_fwrite_arr_index++];
        }
        else
        {
            return 1;
        }
    }
    else
    {
        return 0;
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

/* ************************************************************************** */

KmsgLogWriteThread* kmsg_log_obj = nullptr;

stdio_mock_popen_t stdio_popen_prev;
stdio_mock_pclose_t stdio_pclose_prev;

class KmsgLogWriteThreadtest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fgets_set(&mock_stdio_fgets);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fseek_set(&mock_stdio_fseek);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_popen_prev = stdio_mock_popen_set(&mock_stdio_popen);
        stdio_pclose_prev = stdio_mock_pclose_set(&mock_stdio_pclose);

        // create thread object for the first call
        if (kmsg_log_obj == nullptr)
        {
            kmsg_log_obj = KmsgLogWriteThread::getInstance();
        }
        else
        {
            // restart thread before each test (except the first one)
            // kmsg_log_obj->threadRestart();

            // do not put anything after sleep
            // sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fgets_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fseek_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_popen_set(stdio_popen_prev);
        stdio_mock_pclose_set(stdio_pclose_prev);
    }
};

TEST_F(KmsgLogWriteThreadtest, test)
{
    std::cerr << "KmsgLogWriteThreadtest_0" << std::endl;
    stdio_fseek_fail = 0;
    stdio_fwrite_fail = 0;
    stdio_fopen_fail = 0;

    struct timespec time1;
    kmsg_log_obj->initialize();
    kmsg_log_obj->setTimeUpdateLogStr(time1);
    kmsg_log_obj->initialize();

    kmsg_log_obj->snapshotKmsgLog("dir");

    stdio_popen_fail = 0;
    stdio_fgets_fail = 0;
    stdio_fgets_dmesglog_count = 3;
    stdio_fgets_dmesglog_str = "dmesg_log";

    kmsg_log_obj->snapshotKmsgLog("dir");

    stdio_fgets_dmesglog_str = "dmesg_log_diff";

    kmsg_log_obj->snapshotKmsgLog("dir");

    kmsg_log_obj->snapshotKmsgLog("dir");


    kmsg_log_obj->threadStart();
    sleep(32);
}

TEST_F(KmsgLogWriteThreadtest, logDataWrite_private)
{
    timespec ts;
    kmsg_log_obj->setAccOnLogStr(ts);
    kmsg_log_obj->initialize();
    int key = 0;                                // key=0,1,2,3 completed. No change in coverage.
    for( int i=0 ; i<50000 ; i++)               // i<10000 completed. No change in coverage.
    {
        kmsg_log_obj->logDataWrite(key);        // The else side of logDataWrite is not executed.
    }
}

TEST_F(KmsgLogWriteThreadtest, Destructor)
{
    KmsgLogWriteThread* wobj = new KmsgLogWriteThread();
    delete wobj;
}

TEST_F(KmsgLogWriteThreadtest, terminateAndDeleteThread)
{
    kmsg_log_obj->threadAbort();
    kmsg_log_obj->threadJoin();
    kmsg_log_obj->terminate();
    std::cerr << "KmsgLogWriteThreadtest_1" << std::endl;
}

} // namespace
