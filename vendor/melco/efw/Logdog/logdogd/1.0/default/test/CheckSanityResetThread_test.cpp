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

#include "CheckSanityResetThread.h"

#include <functional>
#include <iostream>

#include "epoll_mock.h"
#include "fcntl_mock.h"
#include "inotify_mock.h"
#include "stat_mock.h"
#include "unistd_mock.h"
#include "stdio_mock.h"

namespace
{

using namespace std::placeholders;
using mitsubishielectric::ahu::logdogdaemon::CheckSanityResetThread;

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

/* *********************** Inotify mock ************************************** */

uint8_t inotify_init_fail = 1;
uint8_t inotify_add_watch_fail = 1;

int mock_inotify_init()
{
    if (!inotify_init_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

int mock_inotify_add_watch()
{
    if (!inotify_add_watch_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* *********************** Unistd mock ************************************** */

struct inotify_event* inotify_events;
size_t read_mock_buf_size;
uint8_t unistd_read_fail = 1;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, inotify_events, read_mock_buf_size);
        return read_mock_buf_size;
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

std::vector<struct epoll_event> events_list;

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
        if (events_list.size() != 0)
        {
            int i = 0;
            for (struct epoll_event ev : events_list)
            {
                events[i] = ev;
            }

            return events_list.size();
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
        return 0;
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
char* stdio_fread_buff = nullptr;
uint8_t stdio_fread_buff_size = 0;

size_t mock_stdio_fread(void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fread_fail)
    {
        if (stdio_fread_buff != nullptr)
        {
            memcpy(ptr, stdio_fread_buff, stdio_fread_buff_size);
        }
        return stdio_fread_buff_size;
    }
    else
    {
        return 0;
    }
}

/* ************************************************************************** */

CheckSanityResetThread* sanity_thread_obj = nullptr;

void notifyBackupRequestCallback_test(int a, int b, int c, int d, std::string e)
{
    return;
}

class CheckSanityResetThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        fcntl_mock_open_set(&mock_fcntl_open);
        inotify_mock_init_set(&mock_inotify_init);
        inotify_mock_add_watch_set(&mock_inotify_add_watch);
        epoll_mock_create_set(&mock_epoll_create);
        epoll_mock_ctl_set(&mock_epoll_ctl);
        epoll_mock_wait_set(&mock_epoll_wait);
        unistd_mock_read_set(&mock_unistd_read);
        stat_mock_stat_set(&mock_stat_stat);
        stdio_mock_fclose_set(&mock_stdio_fclose);
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fdopen_set(&mock_stdio_fdopen);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_fread_set(&mock_stdio_fread);

        // create thread object for the first call
        if (sanity_thread_obj == nullptr)
        {
            sanity_thread_obj = new CheckSanityResetThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            sanity_thread_obj->threadRestart();
            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        fcntl_mock_open_set(nullptr);
        inotify_mock_init_set(nullptr);
        inotify_mock_add_watch_set(nullptr);
        epoll_mock_create_set(nullptr);
        epoll_mock_ctl_set(nullptr);
        epoll_mock_wait_set(nullptr);
        unistd_mock_read_set(nullptr);
        stat_mock_stat_set(nullptr);
        stdio_mock_fclose_set(nullptr);
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fdopen_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_fread_set(nullptr);
    }
};

TEST_F(CheckSanityResetThreadTest, initializeAndStartThread)
{
    std::cerr << "CheckSanityResetThreadTest_0" << std::endl;
    sanity_thread_obj->initialize();

    auto f = std::bind(&notifyBackupRequestCallback_test, _1, _2, _3, _4, _5);
    sanity_thread_obj->addNotifyBackupRequestCallback(f);

    stat_stat_fail = 0;
    sanity_thread_obj->threadStart();
    sleep(1);
}

TEST_F(CheckSanityResetThreadTest, checkSanityReset)
{
    stat_stat_fail = 0;
    sleep(1);
}

TEST_F(CheckSanityResetThreadTest, initializeDetectionSanityReset)
{
    inotify_init_fail = 0;
    sleep(1);

    inotify_add_watch_fail = 0;
    sleep(1);

    epoll_create_fail = 0;
    sleep(1);

    epoll_ctl_fail = 0;
    sleep(1);
}

TEST_F(CheckSanityResetThreadTest, executeDetectionSanityReset)
{
    // errno = EINTR;
    sleep(1);

    epoll_wait_fail = 0;
    sleep(1);

    struct epoll_event epoll_event_obj;
    epoll_event_obj.events |= EPOLLIN;
    events_list.push_back(epoll_event_obj);
    sleep(1);

    /* read inotify event */

    size_t name_len = 3;
    size_t inotify_events_count = 1;
    size_t inotify_struct_size = (sizeof(struct inotify_event) + name_len);

    inotify_events = reinterpret_cast<struct inotify_event*>(
        malloc(inotify_struct_size * inotify_events_count));
    read_mock_buf_size = inotify_struct_size * inotify_events_count;

    inotify_events[0].wd = 0;
    inotify_events[0].len = name_len;
    inotify_events[0].mask = IN_ISDIR | IN_CREATE;
    strcpy(inotify_events[0].name, "a\n");

    unistd_read_fail = 0;
    sleep(1);
}

TEST_F(CheckSanityResetThreadTest, checkSanityResetData)
{
    fcntl_open_fail = 0;
    sleep(1);
}

TEST_F(CheckSanityResetThreadTest, checkSanityReset_private)
{
    stat_stat_fail = 1;
    sanity_thread_obj->checkSanityReset();

    stat_stat_fail = 0;
    sanity_thread_obj->checkSanityReset();
}

TEST_F(CheckSanityResetThreadTest, initializeDetectionSanityReset_private)
{
    bool rtn;
    int iFd;
    int wFd;
    int epollFd;

    inotify_init_fail = 1;
    rtn = sanity_thread_obj->initializeDetectionSanityReset(iFd, wFd, epollFd);
    EXPECT_EQ(false, rtn);
    inotify_init_fail = 0;

    inotify_add_watch_fail = 1;
    rtn = sanity_thread_obj->initializeDetectionSanityReset(iFd, wFd, epollFd);
    EXPECT_EQ(false, rtn);
    inotify_add_watch_fail = 0;

    epoll_create_fail = 1;
    epoll_ctl_fail = 1;
    rtn = sanity_thread_obj->initializeDetectionSanityReset(iFd, wFd, epollFd);
    EXPECT_EQ(false, rtn);

    epoll_create_fail = 0;
    epoll_ctl_fail = 1;
    rtn = sanity_thread_obj->initializeDetectionSanityReset(iFd, wFd, epollFd);
    EXPECT_EQ(false, rtn);

    epoll_create_fail = 0;
    epoll_ctl_fail = 0;
    rtn = sanity_thread_obj->initializeDetectionSanityReset(iFd, wFd, epollFd);
    EXPECT_EQ(true, rtn);
}

TEST_F(CheckSanityResetThreadTest, executeDetectionSanityReset_private)
{
    bool rtn;
    int iFd;
    int wFd;
    int epollFd;

    epoll_wait_fail = 1;
    sanity_thread_obj->executeDetectionSanityReset(iFd, wFd, epollFd);

    epoll_create_fail = 0;
    epoll_ctl_fail = 0;
    rtn = sanity_thread_obj->initializeDetectionSanityReset(iFd, wFd, epollFd);
    EXPECT_EQ(true, rtn);
    epoll_wait_fail = 0;
    sanity_thread_obj->threadAbort();  // Send an abort signal in advance and exit the loop the first time
    sanity_thread_obj->executeDetectionSanityReset(iFd, wFd, epollFd);
}

TEST_F(CheckSanityResetThreadTest, checkSanityResetData_private)
{
    bool rtn;
    stdio_fopen_fail = 1;
    stdio_fread_fail = 1;
    rtn = sanity_thread_obj->checkSanityResetData();
    EXPECT_EQ(false, rtn);

    stdio_fopen_fail = 0;
    stdio_fread_fail = 1;
    rtn = sanity_thread_obj->checkSanityResetData();
    EXPECT_EQ(false, rtn);

    stdio_fopen_fail = 0;
    stdio_fread_fail = 0;
    stdio_fread_buff = "0";
    stdio_fread_buff_size = 1;
    rtn = sanity_thread_obj->checkSanityResetData();
    EXPECT_EQ(false, rtn);

    stdio_fread_buff = "1";
    stdio_fread_buff_size = 1;
    rtn = sanity_thread_obj->checkSanityResetData();
    EXPECT_EQ(true, rtn);
}

TEST_F(CheckSanityResetThreadTest, StopAndDeleteThread)
{
    sanity_thread_obj->threadAbort();
    sanity_thread_obj->threadJoin();
    // delete sanity_thread_obj;
    std::cerr << "CheckSanityResetThreadTest_1" << std::endl;
}

} // namespace
