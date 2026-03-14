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

#include <dirent.h>
#include <string.h>
#include <vector>

#include "EventLog.h"
#include "EventLogWriteThread.h"
#include "VolatileMemoryManager.h"

#include "dirent_mock.h"
#include "stat_mock.h"
#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CyclicLogFileHeader;
using mitsubishielectric::ahu::logdogdaemon::EventLog;
using mitsubishielectric::ahu::logdogdaemon::EventLogWriteThread;
using mitsubishielectric::ahu::logdogdaemon::VolatileMemoryManager;

/* ************************* Dirent mock ************************************ */
uint8_t dirent_scandir_fail = 1;
std::vector<struct dirent> dirent_scandir_namelist;

int mock_dirent_scandir(const char* dirp, struct dirent*** namelist,
    int (*filter)(const struct dirent*),
    int (*compar)(const struct dirent**,
        const struct dirent**))
{
    if (!dirent_scandir_fail)
    {
        *namelist = (struct dirent**)malloc(
            sizeof(struct dirent*) * dirent_scandir_namelist.size());
        for (size_t i = 0; i < dirent_scandir_namelist.size(); ++i)
        {
            (*namelist)[i] = (struct dirent*)malloc(sizeof(struct dirent));
            strcpy((*namelist)[i]->d_name, dirent_scandir_namelist[i].d_name);
        }

        return dirent_scandir_namelist.size();
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* ************************* Stdio mock ************************************* */

uint8_t stdio_fread_fail = 1;
int stdio_fread_cycliclogfile_tail_addr = -1;
int stdio_fread_offset = 0;

size_t mock_stdio_fread(void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fread_fail)
    {
        ((CyclicLogFileHeader*)ptr)->tail_addr
            = stdio_fread_cycliclogfile_tail_addr;
        ((CyclicLogFileHeader*)ptr)->write_addr[0] = stdio_fread_offset;
        ((CyclicLogFileHeader*)ptr)->write_addr[1] = stdio_fread_offset;
        return 1;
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

uint8_t stdio_fopen_fail = 1;
uint8_t stdio_fopen_rbplus_fail = 1;
FILE stdio_file_obj;

FILE* mock_stdio_fopen(const char* filename, const char* mode)
{
    if (!stdio_fopen_fail)
    {
        if (stdio_fopen_rbplus_fail && (strcmp("rb+", mode) == 0))
        {
            return NULL;
        }
        else
        {
            return &stdio_file_obj;
        }
    }
    else
    {
        return NULL;
    }
}

/* ************************************************************************** */

/* ************************* Stat mock ************************************** */

uint8_t stat_stat_fail = 1;
off_t stat_stat_st_size = 0;

int mock_stat_stat(const char* path, struct stat* buf)
{
    if (!stat_stat_fail)
    {
        buf->st_size = stat_stat_st_size;
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

EventLogWriteThread* eventlog_thread_obj = nullptr;

class EventLogWriteThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stat_mock_stat_set(&mock_stat_stat);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fseek_set(&mock_stdio_fseek);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fread_set(&mock_stdio_fread);
        dirent_mock_scandir_set(&mock_dirent_scandir);

        // create thread object for the first call
        if (eventlog_thread_obj == nullptr)
        {
            eventlog_thread_obj = new EventLogWriteThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            eventlog_thread_obj->threadRestart();

            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        stat_mock_stat_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fseek_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fread_set(nullptr);
        dirent_mock_scandir_set(nullptr);
    }
};

TEST_F(EventLogWriteThreadTest, initializeAndStartThread)
{
    std::cerr << "EventLogWriteThreadTest_0" << std::endl;
    stdio_fopen_fail = 0;
    stdio_fseek_fail = 0;
    stdio_fwrite_fail = 0;
    stdio_fclose_fail = 0;
    stdio_fread_fail = 0;
    stdio_fopen_rbplus_fail = 0;
    eventlog_thread_obj->initialState();
    stat_stat_fail = 0;
    eventlog_thread_obj->initialize();

    VolatileMemoryManager::getInstance()->backupPrepareNotify();
    std::vector<uint8_t> data0 { 0 };
    EventLog::addEventLog(data0);
    std::vector<uint8_t> data { 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 };
    EventLog::addEventLog(data);

    eventlog_thread_obj->threadStart();
    sleep(1);
}

TEST_F(EventLogWriteThreadTest, initialState)
{
    eventlog_thread_obj->initialState();
}

TEST_F(EventLogWriteThreadTest, logDataWrite)
{
    stdio_fwrite_ret_arr.push_back(10);
    stdio_fwrite_ret_arr.push_back(32);
    std::vector<uint8_t> data { 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1 };
    EventLog::addEventLog(data);
    stdio_fopen_rbplus_fail = 1;
    eventlog_thread_obj->threadRestart();
    sleep(1);
    stdio_fopen_rbplus_fail = 0;

    size_t larger_than_file_size = 20001;

    std::vector<uint8_t> data1(larger_than_file_size, 1);
    data[0] = 2000;
    EventLog::addEventLog(data1);
    eventlog_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(EventLogWriteThreadTest, setCyclicLogHeaderFile)
{
    stat_stat_fail = 0;
    stdio_fopen_rbplus_fail = 1;
    eventlog_thread_obj->initialize();
    stdio_fopen_rbplus_fail = 0;
}

TEST_F(EventLogWriteThreadTest, snapshotEventLog)
{
    EventLogWriteThread::snapshotEventLog("dirname");

    stdio_fopen_fail = 0;
    stdio_fopen_rbplus_fail = 0;

    dirent_scandir_fail = 0;
    struct dirent dirent_obj1;
    strcpy(dirent_obj1.d_name, "dirname\0");
    dirent_scandir_namelist.push_back(dirent_obj1);
    EventLogWriteThread::snapshotEventLog("dirname");
}

TEST_F(EventLogWriteThreadTest, generateEventLog)
{
    stdio_fread_fail = 1;
    EventLogWriteThread::snapshotEventLog("dirname");
    stdio_fread_fail = 0;

    stdio_fread_cycliclogfile_tail_addr = 0;

    EventLogWriteThread::snapshotEventLog("dirname");

    stdio_fseek_fail = 1;
    EventLogWriteThread::snapshotEventLog("dirname");
    stdio_fseek_fail = 0;

    stdio_fread_cycliclogfile_tail_addr = -1;

    stdio_fseek_fail = 1;
    EventLogWriteThread::snapshotEventLog("dirname");
    stdio_fseek_fail = 0;

    stdio_fread_offset = 32;
    EventLogWriteThread::snapshotEventLog("dirname");
    stdio_fread_offset = 0;
}

TEST_F(EventLogWriteThreadTest, generateEventLog2)
{
    std::string dirPath = "dirname";

    stdio_fseek_fail = 0;
    stdio_fread_fail = 0;
    stdio_fread_cycliclogfile_tail_addr = 0;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);

    stdio_fread_offset = 32;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);
    stdio_fread_offset = 0;

    stdio_fread_cycliclogfile_tail_addr = -1;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);

    stdio_fread_offset = 32;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);
    stdio_fread_offset = 0;
    stdio_fread_cycliclogfile_tail_addr = 0;

    stdio_fseek_fail = 1;
    stdio_fread_fail = 0;
    stdio_fread_cycliclogfile_tail_addr = 0;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);

    stdio_fread_offset = 32;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);
    stdio_fread_offset = 0;

    stdio_fread_cycliclogfile_tail_addr = -1;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);

    stdio_fread_offset = 32;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);
    stdio_fread_offset = 0;
    stdio_fread_cycliclogfile_tail_addr = 0;

    stdio_fseek_fail = 0;
    stdio_fread_fail = 1;
    stdio_fread_cycliclogfile_tail_addr = 0;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);

    stdio_fread_offset = 32;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);
    stdio_fread_offset = 0;

    stdio_fread_cycliclogfile_tail_addr = -1;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);

    stdio_fread_offset = 32;
    eventlog_thread_obj->generateEventLog(&stdio_file_obj, dirPath);
    stdio_fread_fail = 0;
    stdio_fread_offset = 0;
    stdio_fread_cycliclogfile_tail_addr = 0;
}

TEST_F(EventLogWriteThreadTest, setCyclicLogHeaderFile2)
{
    CyclicLogFileHeader header;
    char* logVersion = "1.0";
    int writeStartPoint = 1;
    int paramMapKey = 0;
    bool fileExist = true;
    int fixedsize = 16;

    stdio_fread_fail = 1;
    eventlog_thread_obj->setCyclicLogHeaderFile(header, logVersion, writeStartPoint,
                                                paramMapKey, fileExist, fixedsize);

    stdio_fread_fail = 0;
    eventlog_thread_obj->setCyclicLogHeaderFile(header, logVersion, writeStartPoint,
                                                paramMapKey, fileExist, fixedsize);
}

TEST_F(EventLogWriteThreadTest, writeEventLog)
{
    char* data = "1234567890123456";
    unsigned int dataSize = 16;
    std::string dirPath1 = "error";
    eventlog_thread_obj->writeEventLog((unsigned char*)data, dataSize, dirPath1);

    std::string dirPath2 = "dirname";
    eventlog_thread_obj->writeEventLog((unsigned char*)data, dataSize, dirPath2);
}

TEST_F(EventLogWriteThreadTest, backupEventLog)
{
    stat_stat_fail = 1;
    stat_stat_st_size = 16;
    eventlog_thread_obj->backupEventLog();

    stat_stat_fail = 0;
    stat_stat_st_size = 16;
    int w_backupNum = eventlog_thread_obj->m_backupNum;
    eventlog_thread_obj->m_backupNum = 0;
    eventlog_thread_obj->backupEventLog();

    stat_stat_fail = 0;
    stat_stat_st_size = 16;
    eventlog_thread_obj->m_backupNum = w_backupNum;
    eventlog_thread_obj->backupEventLog();
}

TEST_F(EventLogWriteThreadTest, stopAndDeleteThread)
{
    eventlog_thread_obj->threadAbort();
    eventlog_thread_obj->threadJoin();
    eventlog_thread_obj->terminate();
    delete eventlog_thread_obj;
    std::cerr << "EventLogWriteThreadTest_1" << std::endl;
}

} // namespace
