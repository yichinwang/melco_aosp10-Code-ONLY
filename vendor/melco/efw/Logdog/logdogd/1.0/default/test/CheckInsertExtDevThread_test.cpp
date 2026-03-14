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

#include "CheckInsertExtDevThread.h"
#include "ConfigFileManager.h"

#include <chrono>
#include <errno.h>
#include <functional>
#include <iostream>
#include <stdlib.h>
#include <string.h>
#include <sys/inotify.h>
#include <vector>

#include "epoll_mock.h"
#include "inotify_mock.h"
#include "stat_mock.h"
#include "unistd_mock.h"

namespace
{
using namespace std::placeholders;
using mitsubishielectric::ahu::logdogdaemon::CheckInsertExtDevThread;
using mitsubishielectric::ahu::logdogdaemon::ConfigFileManager;
using mitsubishielectric::ahu::logdogdaemon::LDD_STORAGE_PATH;
using mitsubishielectric::ahu::logdogdaemon::LogdogConfig;

/* ************************* Stat mock ************************************** */

uint8_t stat_stat_fail = 1;
uint8_t stat_stat_timeout_thread_fail = 0;
char stat_stat_fail_filename[] = "a";

enum stat_backup_type_t
{
    NO_BACKUP,
    LDD_SPECIAL_FILE_KIND_BUGREPORT,
    LDD_SPECIAL_FILE_KIND_LOGGET,
    LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB,
    LDD_SPECIAL_FILE_KIND_SNAPSHOT,
    LDD_SPECIAL_FILE_KIND_PERIODIC,
    LDD_SPECIAL_FILE_KIND_SCREENCAPTURE
};

stat_backup_type_t stat_backup_type = NO_BACKUP;
stat_backup_type_t stat_backup_type2 = NO_BACKUP;
uint8_t stat_stat_testtest = 1;

int mock_stat_stat(const char* path, struct stat* buf)
{
    if (stat_stat_timeout_thread_fail)
    {
        if (std::string(path) == std::string(LDD_STORAGE_PATH + "/" +
          stat_stat_fail_filename + "\n"))
        {
            return -1;
        }
        if (std::string(path) == "testtest")
        {
            if (stat_stat_testtest)
            {
                stat_stat_testtest = 0;
                return 0;
            }
            return -1;
        }
    }

    if (!stat_stat_fail)
    {
        buf->st_mode = S_IFDIR;
        buf->st_size = 0;
        LogdogConfig* logdogConfig
            = ConfigFileManager::getInstance().getLogdogConfig();

        switch (stat_backup_type2)
        {
        case LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB:
            if (strstr(path,
                   logdogConfig->getExternalMemoryBackupSpecialFileSnapshotToUsb().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type2 = NO_BACKUP;
            }
            return 0;
        case LDD_SPECIAL_FILE_KIND_SNAPSHOT:
            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFileSnapshot().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type2 = NO_BACKUP;
            }
            return 0;
            break;
        default:
            break;
        }

        switch (stat_backup_type)
        {
        case LDD_SPECIAL_FILE_KIND_BUGREPORT:
            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFileBugreport().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type = NO_BACKUP;
            }
            return 0;
            break;
        case LDD_SPECIAL_FILE_KIND_LOGGET:
            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFileUsb().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type = NO_BACKUP;
            }
            return 0;
            break;
        case LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB:
            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFileSnapshotToUsb().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type = NO_BACKUP;
            }
            return 0;
            break;
        case LDD_SPECIAL_FILE_KIND_SNAPSHOT:
            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFileSnapshot().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type = NO_BACKUP;
            }
            return 0;
            break;
        case LDD_SPECIAL_FILE_KIND_PERIODIC:

            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFilePeriodic().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type = NO_BACKUP;
            }
            return 0;
            break;
        case LDD_SPECIAL_FILE_KIND_SCREENCAPTURE:
            if (strstr(path,
                    logdogConfig->getExternalMemoryBackupSpecialFileScreenCapture().c_str()))
            {
                buf->st_mode = S_IFREG;
                buf->st_size = 0;
                stat_backup_type = NO_BACKUP;
            }
            return 0;
            break;
        case NO_BACKUP:
            return 0;
            break;
        }
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

/* *********************** Unistd mock ************************************** */

struct inotify_event* unistd_inotify_events;
size_t unistd_read_mock_buf_size;
uint8_t unistd_read_fail = 1;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, unistd_inotify_events, unistd_read_mock_buf_size);
        return unistd_read_mock_buf_size;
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

/* ************************ Epoll mock ************************************** */

uint8_t epoll_create_fail = 1;
uint8_t epoll_ctl_fail = 1;
uint8_t epoll_wait_fail = 1;
uint8_t epoll_wait_abort = 0;

std::vector<struct epoll_event> epoll_events_list;

int mock_epoll_create(int size)
{
    if (!epoll_create_fail)
    {
        return 1; // returns file descriptor. It must be above zero for success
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

CheckInsertExtDevThread* usb_thread_obj = nullptr;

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

            epoll_events_list.clear();
            return sizeof(epoll_event);
            // return epoll_events_list.size();
        }
        else
        {
            if(epoll_wait_abort)
            {
                // Send an abort signal with no data.
                usb_thread_obj->threadAbort();
            }
            return 0;
        }
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

void notifyBackupRequestCallback_test(int a, int b, int c, int d, std::string e)
{
    return;
}

void notifyScreencaptureRequestCallback_test(int a)
{
    return;
}

class CheckInsertExtDevThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        inotify_mock_init_set(&mock_inotify_init);
        inotify_mock_add_watch_set(&mock_inotify_add_watch);
        epoll_mock_create_set(&mock_epoll_create);
        epoll_mock_ctl_set(&mock_epoll_ctl);
        epoll_mock_wait_set(&mock_epoll_wait);
        unistd_mock_read_set(&mock_unistd_read);
        stat_mock_stat_set(&mock_stat_stat);

        // create thread object for the first call
        if (usb_thread_obj == nullptr)
        {
            usb_thread_obj = new CheckInsertExtDevThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            usb_thread_obj->threadRestart();
            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        inotify_mock_init_set(nullptr);
        inotify_mock_add_watch_set(nullptr);
        epoll_mock_create_set(nullptr);
        epoll_mock_ctl_set(nullptr);
        epoll_mock_wait_set(nullptr);
        unistd_mock_read_set(nullptr);
        stat_mock_stat_set(nullptr);
    }
};

TEST_F(CheckInsertExtDevThreadTest, initializeAndStartThread)
{
    std::cerr << "CheckInsertExtDevThreadTest_0" << std::endl;
    usb_thread_obj->initialize();

    auto f = std::bind(&notifyBackupRequestCallback_test, _1, _2, _3, _4, _5);
    usb_thread_obj->addNotifyBackupRequestCallback(f);

    stat_stat_fail = 0;
    usb_thread_obj->threadStart();
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, InitAndExecDetectionExtDev)
{
    int iFd = 0;
    int wFd = 0;
    int epollFd = 0;

    usb_thread_obj->initializeDetectionExtDev(iFd, wFd, epollFd);
    sleep(1);

    stat_stat_fail = 0;
    usb_thread_obj->initializeDetectionExtDev(iFd, wFd, epollFd);
    sleep(1);

    inotify_init_fail = 0;
    inotify_add_watch_fail = 0;
    usb_thread_obj->initializeDetectionExtDev(iFd, wFd, epollFd);
    sleep(1);

    epoll_create_fail = 0;
    epoll_ctl_fail = 0;
    epoll_wait_fail = 0;
    usb_thread_obj->initializeDetectionExtDev(iFd, wFd, epollFd);

    struct epoll_event event1;
    event1.events = EPOLLIN;
    epoll_events_list.push_back(event1);

    size_t name_len = 5;
    size_t inotify_events_count = 2;
    size_t inotify_struct_size = (sizeof(struct inotify_event) + name_len);

    unistd_inotify_events = reinterpret_cast<struct inotify_event*>(
        malloc(inotify_struct_size * inotify_events_count));
    unistd_read_mock_buf_size = inotify_struct_size * inotify_events_count;

    unistd_inotify_events[0].wd = 0;
    unistd_inotify_events[0].len = name_len;
    unistd_inotify_events[0].mask = IN_ISDIR | IN_CREATE;
    strcpy(unistd_inotify_events[0].name, "usb\0");

    char* tmp1 = reinterpret_cast<char*>(unistd_inotify_events);
    tmp1 = tmp1 + inotify_struct_size;
    struct inotify_event* tmp2
        = reinterpret_cast<struct inotify_event*>(tmp1);

    tmp2->wd = 0;
    tmp2->len = name_len;
    tmp2->mask = IN_ISDIR | IN_DELETE;
    strcpy(tmp2->name, "sd\0");

    unistd_read_fail = 0;

    epoll_wait_abort = 1;
    sleep(1);
    usb_thread_obj->executeDetectionExtDev(iFd, wFd, epollFd);
    sleep(1);

    iFd = 0;
    wFd = 0;
    epollFd = 0;

    stat_stat_fail  = 1;
    inotify_init_fail = 1;
    inotify_add_watch_fail = 1;
    epoll_create_fail = 1;
    epoll_ctl_fail = 1;
    epoll_wait_fail = 1;
    epoll_wait_abort = 0;
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, timeoutThread2)
{
    stat_stat_fail = 0;
    stat_stat_timeout_thread_fail = 1;
    const std::string tagString = "tagString";
    const std::string extDevPath = "testtest";
    // const std::string extDevPath = "~/temp";     // No change in coverage
    stat_stat_testtest = 1;
    usb_thread_obj->timeoutThread(LDD_OUTPUT_KIND_STANDARD, 2, tagString, extDevPath, 1);
    stat_stat_testtest = 1;
    usb_thread_obj->timeoutThread(LDD_OUTPUT_KIND_USB_MEMORY, 2, tagString, extDevPath, 1);
    stat_stat_testtest = 1;
    usb_thread_obj->timeoutThread(LDD_OUTPUT_KIND_SD_CARD, 2, tagString, extDevPath, 1);
    stat_stat_fail  = 1;
    stat_stat_timeout_thread_fail = 1;
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, judgeBackupKind2)
{
    int outputKind = 0;
    int bkReqKind = 0;
    std::string tagString;

    stat_stat_fail = 0;
    stat_stat_timeout_thread_fail = 0;
    stat_backup_type = LDD_SPECIAL_FILE_KIND_BUGREPORT;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_LOGGET;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);
    stat_backup_type = LDD_SPECIAL_FILE_KIND_LOGGET;
    stat_backup_type2 = LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);
    stat_backup_type = LDD_SPECIAL_FILE_KIND_LOGGET;
    stat_backup_type2 = LDD_SPECIAL_FILE_KIND_SNAPSHOT;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_SNAPSHOT;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_PERIODIC;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_SCREENCAPTURE;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    sleep(1);

    auto f = std::bind(&notifyScreencaptureRequestCallback_test, _1);
    usb_thread_obj->addNotifyScreencaptureRequestCallback(f);
    stat_backup_type = LDD_SPECIAL_FILE_KIND_SCREENCAPTURE;
    usb_thread_obj->judgeBackupKind(&outputKind, &bkReqKind, &tagString);
    stat_stat_fail  = 1;
    stat_stat_timeout_thread_fail = 1;
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, checkSpecialFile)
{
    const std::string extDevPath = "testtest";
    // const std::string extDevPath = "~/temp";     // No change in coverage
    usb_thread_obj->checkSpecialFile(extDevPath);
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, checkInsertUsb)
{
    stat_stat_fail = 0;
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, initializeDetectionUSB)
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

TEST_F(CheckInsertExtDevThreadTest, executeDetectionUSB)
{
    // errno = EINTR;
    sleep(1);

    epoll_wait_fail = 0;
    sleep(1);

    struct epoll_event event1;
    event1.events = EPOLLIN;
    epoll_events_list.push_back(event1);
    sleep(1);

/* ****************** unistd_inotify_events initialization ****************** */

    size_t name_len = 5;
    size_t inotify_events_count = 2;
    size_t inotify_struct_size = (sizeof(struct inotify_event) + name_len);

    unistd_inotify_events = reinterpret_cast<struct inotify_event*>(
        malloc(inotify_struct_size * inotify_events_count));
    unistd_read_mock_buf_size = inotify_struct_size * inotify_events_count;

    unistd_inotify_events[0].wd = 0;
    unistd_inotify_events[0].len = name_len;
    unistd_inotify_events[0].mask = IN_ISDIR | IN_CREATE;
    strcpy(unistd_inotify_events[0].name, "usb\0");

    char* tmp1 = reinterpret_cast<char*>(unistd_inotify_events);
    tmp1 = tmp1 + inotify_struct_size;
    struct inotify_event* tmp2
        = reinterpret_cast<struct inotify_event*>(tmp1);

    /* Add inotify_event for each type of logging */

    tmp2->wd = 0;
    tmp2->len = name_len;
    tmp2->mask = IN_ISDIR | IN_DELETE;
    strcpy(tmp2->name, "sd\0");

    unistd_read_fail = 0;
    sleep(1);

/* ************************************************************************ */
}

TEST_F(CheckInsertExtDevThreadTest, judgeBackupKind)
{
    stat_backup_type = LDD_SPECIAL_FILE_KIND_BUGREPORT;
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_LOGGET;
    sleep(1);
    stat_backup_type = LDD_SPECIAL_FILE_KIND_LOGGET;
    stat_backup_type2 = LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB;
    sleep(1);
    stat_backup_type = LDD_SPECIAL_FILE_KIND_LOGGET;
    stat_backup_type2 = LDD_SPECIAL_FILE_KIND_SNAPSHOT;
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_SNAPSHOT_TO_USB;
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_SNAPSHOT;
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_PERIODIC;
    sleep(1);

    stat_backup_type = LDD_SPECIAL_FILE_KIND_SCREENCAPTURE;
    sleep(1);

    auto f = std::bind(&notifyScreencaptureRequestCallback_test, _1);
    usb_thread_obj->addNotifyScreencaptureRequestCallback(f);
    stat_backup_type = LDD_SPECIAL_FILE_KIND_SCREENCAPTURE;
    sleep(1);
}

TEST_F(CheckInsertExtDevThreadTest, timeoutThread)
{
    stat_stat_timeout_thread_fail = 1;
    stat_backup_type = LDD_SPECIAL_FILE_KIND_PERIODIC;
    sleep(1);
    stat_stat_timeout_thread_fail = 0;
}

TEST_F(CheckInsertExtDevThreadTest, stopAndDeleteThread)
{
    usb_thread_obj->threadAbort();
    usb_thread_obj->threadJoin();
    //delete usb_thread_obj;
    free(unistd_inotify_events);
    std::cerr << "CheckInsertExtDevThreadTest_1" << std::endl;
}

} // namespace
