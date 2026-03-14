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

#include <iostream>
#include <stdlib.h>
#include <string.h>

#include "CyclicLogWriteThread.h"

#include "epoll_mock.h"
#include "fcntl_mock.h"
#include "ioctl_mock.h"
#include "stat_mock.h"
#include "unistd_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ConfigFileManager;
using mitsubishielectric::ahu::logdogdaemon::CyclicLogDefTable;
using mitsubishielectric::ahu::logdogdaemon::CyclicLogWriteThread;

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

/* ************************* Ioctl mock ************************************** */

uint8_t ioctl_ioctl_fail = 1;

int mock_ioctl_ioctl(int fd, unsigned long request)
{
    if (!ioctl_ioctl_fail)
    {
        return 1;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* *********************** Unistd mock ************************************** */

char* unistd_read_buf;
size_t unistd_read_mock_buf_size;
uint8_t unistd_read_fail = 1;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, unistd_read_buf, unistd_read_mock_buf_size);
        return unistd_read_mock_buf_size;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* ************************ Epoll mock ************************************** */

uint8_t epoll_create_fail = 1;
uint8_t epoll_ctl_fail = 1;
uint8_t epoll_wait_fail = 1;

std::vector<struct epoll_event> epoll_events_list;

int mock_epoll_create(int size)
{
    if (!epoll_create_fail)
    {
        return 1; // returns file descriptor. It must be above zero for
            // success
    }
    else
    {
        return -1;
    }
}

int mock_epoll_ctl(int epfd, int op, int fd, struct epoll_event* event)
{
    if (!epoll_ctl_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

int mock_epoll_wait(int epfd, struct epoll_event* events, int maxevents,
    int timeout)
{
    if (!epoll_wait_fail)
    {
        if (epoll_events_list.size() != 0)
        {
            int i = 0;
            for (struct epoll_event ev : epoll_events_list)
            {
                events[i] = ev;
            }

            return epoll_events_list.size();
        }
        else
        {
            return 0;
        }
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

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

CyclicLogWriteThread* cycliclog_thread_obj = nullptr;

class CyclicLogWriteThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        fcntl_mock_open_set(&mock_fcntl_open);
        epoll_mock_create_set(&mock_epoll_create);
        epoll_mock_ctl_set(&mock_epoll_ctl);
        epoll_mock_wait_set(&mock_epoll_wait);
        unistd_mock_read_set(&mock_unistd_read);
        stat_mock_stat_set(&mock_stat_stat);
        ioctl_mock_ioctl_set(&mock_ioctl_ioctl);

        // create thread object for the first call
        if (cycliclog_thread_obj == nullptr)
        {
            cycliclog_thread_obj = new CyclicLogWriteThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            cycliclog_thread_obj->threadRestart();
            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        fcntl_mock_open_set(nullptr);
        epoll_mock_create_set(nullptr);
        epoll_mock_ctl_set(nullptr);
        epoll_mock_wait_set(nullptr);
        unistd_mock_read_set(nullptr);
        stat_mock_stat_set(nullptr);
        ioctl_mock_ioctl_set(nullptr);
    }
};

TEST_F(CyclicLogWriteThreadTest, initializeAndStartThread)
{
    std::cerr << "CyclicLogWriteThreadTest_0" << std::endl;
    cycliclog_thread_obj->initialize();

    CyclicLogDefTable* cycliclogDefTable
        = ConfigFileManager::getInstance().getCyclicLogDefTable();

    cycliclog_thread_obj->initialize();

    epoll_create_fail = 0;
    cycliclog_thread_obj->initialize();

    fcntl_open_fail = 0;
    cycliclog_thread_obj->initialize();

    ioctl_ioctl_fail = 0;
    cycliclogDefTable->read();
    cycliclog_thread_obj->initialize();

    stat_stat_fail = 0;
    cycliclog_thread_obj->initialize();

    cycliclog_thread_obj->threadStart();
    sleep(1);
}

TEST_F(CyclicLogWriteThreadTest, logWriteTrigger)
{
    struct epoll_event event1;
    event1.data.fd = 1;
    epoll_events_list.push_back(event1);
    epoll_wait_fail = 0;
    cycliclog_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(CyclicLogWriteThreadTest, logDataRead)
{
    unistd_read_fail = 0;
    unistd_read_mock_buf_size = 0;
    cycliclog_thread_obj->threadRestart();
    sleep(1);

    unistd_read_buf = (char*)malloc(sizeof(char) * 6);
    strcpy(unistd_read_buf, "2000\n");
    unistd_read_mock_buf_size = 5;
    cycliclog_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(CyclicLogWriteThreadTest, setCyclicLogHeaderFile)
{
    mitsubishielectric::ahu::logdogdaemon::CyclicLogFileHeader header;
    char *logVersion = "1.0";
    int writeStartPoint = 0;
    int paramMapKey = 0;
    bool retExist = true;
    int fixedsize = 6;
    cycliclog_thread_obj->setCyclicLogHeaderFile(header, logVersion, writeStartPoint,
                                                 paramMapKey, retExist, fixedsize);
}

char logData[1024*1024+1] = "";

TEST_F(CyclicLogWriteThreadTest, writeLogData)
{
    int key = 1;
    char *logDatap = "2000\n";
    int logdataSize;
    bool isLogTimeDatLog;
    isLogTimeDatLog = true;
    logdataSize = 5;
    cycliclog_thread_obj->writeLogData(key, (unsigned char*)logDatap, logdataSize, isLogTimeDatLog);
    cycliclog_thread_obj->threadRestart();
    sleep(1);
    logdataSize = 1024*1024;
    isLogTimeDatLog = false;
    cycliclog_thread_obj->writeLogData(key, (unsigned char*)logData, logdataSize, isLogTimeDatLog);
    cycliclog_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(CyclicLogWriteThreadTest, logTimeDatWrite)
{
    mitsubishielectric::ahu::logdogdaemon::LogTimeInfo logTimeDat;
    cycliclog_thread_obj->logTimeDatWrite(logTimeDat);
}

TEST_F(CyclicLogWriteThreadTest, makeLogTimeDat)
{
    cycliclog_thread_obj->makeLogTimeDat();
}

TEST_F(CyclicLogWriteThreadTest, stopAndDeleteThread)
{
    cycliclog_thread_obj->threadAbort();
    cycliclog_thread_obj->threadJoin();
    cycliclog_thread_obj->terminate();
    delete cycliclog_thread_obj;
    std::cerr << "CyclicLogWriteThreadTest_1" << std::endl;
}

} // namespace
