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

#include "LogWriteThreadBase.h"

#include "stat_mock.h"
#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogWriteThreadBase;

class LogWriteThreadMock : public LogWriteThreadBase
{
public:
    LogWriteThreadMock(LDD_LOG_KIND kind, const std::string &name)
        : LogWriteThreadBase(kind, name)
    {
    }

    void logDataWrite(int key)
    {
        return;
    }

    bool logWriteTrigger()
    {
        return false;
    }

    bool logDataRead(int key)
    {
        LogWriteThreadBase::logDataRead(key);
        return false;
    }

    void logDataWritePostProcess(int key)
    {
        LogWriteThreadBase::logDataWritePostProcess(key);
    }

    void threadPostProcess()
    {
        LogWriteThreadBase::threadPostProcess();
    }

    int getOneRecDataSize(void* data)
    {
        LogWriteThreadBase::getOneRecDataSize(data);
        return 0;
    };
};

/* ************************* Stat mock ************************************** */

uint8_t stat_stat_fail = 1;

int mock_stat_stat(const char* path, struct stat* buf)
{
    if (!stat_stat_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* ************************* Stdio mock ************************************* */

uint8_t stdio_fread_fail = 1;
size_t stdio_fread_ret = 1;
char* stdio_fread_buf = nullptr;

size_t
mock_stdio_fread(void* ptr, size_t size, size_t count, FILE* stream)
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

LogWriteThreadMock* logwrite_thread_obj_1 = nullptr;
LogWriteThreadMock* logwrite_thread_obj_2 = nullptr;
LogWriteThreadMock* logwrite_thread_obj_3 = nullptr;

class LogWriteThreadBaseTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fread_set(&mock_stdio_fread);
        stat_mock_stat_set(&mock_stat_stat);
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fread_set(nullptr);
        stat_mock_stat_set(nullptr);
    }
};

TEST_F(LogWriteThreadBaseTest, initializeAndStartThreads)
{
    std::cerr << "LogWriteThreadBaseTest_0" << std::endl;
    logwrite_thread_obj_1 = new LogWriteThreadMock(LDD_LOG_KIND_KMSG, "KMSG");
    logwrite_thread_obj_2 = new LogWriteThreadMock(LDD_LOG_KIND_EVENTLOG, "EVENTLOG");
    logwrite_thread_obj_3 = new LogWriteThreadMock(LDD_LOG_KIND_CYCLIC, "CYCLIC");

    logwrite_thread_obj_1->initialize();
    logwrite_thread_obj_1->logWrite();
}

TEST_F(LogWriteThreadBaseTest, testParentOverridedFunctions)
{
    logwrite_thread_obj_1->logDataRead(0);
    logwrite_thread_obj_1->logDataWritePostProcess(0);
    logwrite_thread_obj_1->threadPostProcess();
    logwrite_thread_obj_1->getOneRecDataSize(nullptr);
}

TEST_F(LogWriteThreadBaseTest, writeDataVolatileSizeCheck)
{
    logwrite_thread_obj_1->writeDataVolatileSizeCheck("", 0, 0);
}

TEST_F(LogWriteThreadBaseTest, checkTextLogTerminate)
{
    logwrite_thread_obj_1->checkTextLogTerminate("[123456.12345]");
}

TEST_F(LogWriteThreadBaseTest, stopAndDeleteThreads)
{
    delete logwrite_thread_obj_1;
    delete logwrite_thread_obj_2;
    delete logwrite_thread_obj_3;
    std::cerr << "LogWriteThreadBaseTest_1" << std::endl;
}

} // namespace
