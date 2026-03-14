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

#include "BugreportStoppedTimeoutThread.h"
#include "CollectInfoManagerThread.h"
#include "ConfigFileManager.h"
#include "LogBackupQueueController.h"
#include "SerialLogDefTable.h"
#include "SnapshotLogBackupThread.h"
#include "VehicleConfigClient.h"
#include "logdogdDefine.h"

#include "cutils/properties.h"
#include <chrono>
#include <errno.h>
#include <functional>
#include <iostream>
#include <stdlib.h>
#include <string.h>
#include <vector>

#include "android-base/properties.h"
#include "stat_mock.h"
#include "stdio_mock.h"
#include "unistd_mock.h"

namespace
{

using namespace std::placeholders;
using android::base::SetProperty;
using mitsubishielectric::ahu::logdogdaemon::CollectInfoManagerThread;
using mitsubishielectric::ahu::logdogdaemon::ConfigFileManager;
using mitsubishielectric::ahu::logdogdaemon::
    LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT;
using mitsubishielectric::ahu::logdogdaemon::LDD_LOGDOG_BUGREPORT_PROPERTY;
using mitsubishielectric::ahu::logdogdaemon::LDD_MAX_REQUEST_NO;
using mitsubishielectric::ahu::logdogdaemon::LogBackupQueueController;
using mitsubishielectric::ahu::logdogdaemon::SerialLogDefTable;
using mitsubishielectric::ahu::logdogdaemon::SnapshotLogBackupThread;
using mitsubishielectric::ahu::logdogdaemon::VehicleConfigClient;

/* ************************* Unistd mock ************************************ */

uint8_t unistd_read_fail = 1;
char* unistd_read_buf = nullptr;
size_t unistd_read_buf_size = 0;

int mock_unistd_read(int fildes, void* buf, size_t nbyte)
{
    if (!unistd_read_fail)
    {
        memcpy(buf, unistd_read_buf, unistd_read_buf_size);
        return unistd_read_buf_size;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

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

uint8_t stdio_fwrite_fail = 1;

size_t mock_stdio_fwrite(const void* ptr, size_t size, size_t count,
  FILE* stream)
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

/* ************************************************************************** */

SnapshotLogBackupThread* snapshot_thread_obj = nullptr;
LogBackupQueueController* queue_controller_obj = nullptr;
struct SnapshotLogBackupInfo backupInfo;
int backupInfo_result;
int requestNo;

class SnapshotLogBackupThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stat_mock_stat_set(&mock_stat_stat);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        unistd_mock_read_set(&mock_unistd_read);

        if (queue_controller_obj == nullptr)
        {
            queue_controller_obj = &LogBackupQueueController::getInstance();
        }

        // create thread object for the first call
        if (snapshot_thread_obj == nullptr)
        {
            snapshot_thread_obj = new SnapshotLogBackupThread();
        }
        else
        {
            // restart thread before each test (except the first one)
            // snapshot_thread_obj->threadRestart();
            // do not put anything after sleep
            // sleep(1);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        stat_mock_stat_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        unistd_mock_read_set(nullptr);
    }
};

char buff[1024];

TEST_F(SnapshotLogBackupThreadTest, initializeAndStartThread)
{
    unistd_read_fail = 0;
    unistd_read_buf = buff;
    unistd_read_buf_size = sizeof(buff);

    stat_stat_fail = 0;
    snapshot_thread_obj->initialize();

    int backupResult;
    LogBackupQueueController::getInstance().addQueue(backupInfo,
        &backupResult);

    snapshot_thread_obj->threadStart();
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, logBackupExecute)
{
    std::cerr << "SnapshotLogBackupThreadTest_0" << std::endl;
    /* CollectInfoManagerThread - release all occupied request numbers */
    CollectInfoManagerThread* obj_ = CollectInfoManagerThread::getInstance();
    obj_->threadRestart();
    for (int i = 0; i < LDD_MAX_REQUEST_NO; i++)
    {
        obj_->setAcquireComplete(i, "dirname");
        // obj_->threadJoinCollectInfoAcquire(i);
        obj_->checkAcquireComplete();
    }

    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    backupInfo.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);
    snapshot_thread_obj->threadRestart();
    sleep(1);

    // *****************

    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    backupInfo.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);
    snapshot_thread_obj->threadRestart();
    sleep(1);

    // *****************

    requestNo
        = obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);

    backupInfo.triggerType = LDD_TRIGGER_TYPE_RESET_KPANIC;
    backupInfo.backupKind = LDD_EXT_KIND_LOGGET;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);
    snapshot_thread_obj->threadRestart();
    sleep(1);

    // *****************

    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    backupInfo.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);

    snapshot_thread_obj->threadRestart();
    sleep(1);

    // *****************

    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);

    snapshot_thread_obj->threadRestart();
    snapshot_thread_obj->backupCancel();
    sleep(1);

    // *****************

    backupInfo.backupKind = LDD_EXT_KIND_PERIODIC;
    backupInfo.triggerType = LDD_OUTPUT_KIND_USB_MEMORY;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);
    snapshot_thread_obj->threadRestart();
    sleep(1);

    // *****************
    backupInfo.backupKind = LDD_EXT_KIND_BUGREPORT;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);
    backupInfo.outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
    snapshot_thread_obj->threadRestart();
    sleep(1);
    // cause timeout error if commented (takes a lot of time)
    android::base::SetProperty(LDD_LOGDOG_BUGREPORT_PROPERTY, "stopped");

    // *****************

    backupInfo.backupKind = LDD_EXT_KIND_BUGREPORT;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);
    backupInfo.outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
    snapshot_thread_obj->threadRestart();
    sleep(1);
    android::base::SetProperty(LDD_LOGDOG_BUGREPORT_PROPERTY, "stopped");

    // *****************

    backupInfo.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    backupInfo.tagString = "tag";
    snapshot_thread_obj->setLogBackupInfo(backupInfo);

    snapshot_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, backupCancel)
{
    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);

    ConfigFileManager::getInstance().readSerialLogDefTable();

    snapshot_thread_obj->threadRestart();
    snapshot_thread_obj->backupCancel();
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, backupLogdogSerialLog)
{
    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    snapshot_thread_obj->setLogBackupInfo(backupInfo);

    snapshot_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, backupCancelDisposal)
{
    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    property_set("vendor.vcd", "running");
    VehicleConfigClient::getInstance().initialize();
    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    queue_controller_obj->addQueue(backupInfo, &backupInfo_result);
    snapshot_thread_obj->threadRestart();
    // while (!(snapshot_thread_obj->isBackupCancel()))
    // {
    //   snapshot_thread_obj->backupCancel();
    // }
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, backupCancel2)
{
    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    property_set("vendor.vcd", "running");
    VehicleConfigClient::getInstance().initialize();
    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    queue_controller_obj->addQueue(backupInfo, &backupInfo_result);
    snapshot_thread_obj->threadRestart();
    // while (!(snapshot_thread_obj->isBackupCancel()))
    // {
    //   snapshot_thread_obj->backupCancel();
    // }
    sleep(1);

    property_set("vendor.vcd", "running");
    VehicleConfigClient::getInstance().initialize();
    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    snapshot_thread_obj->threadRestart();
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, execSnapshot)
{
    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    property_set("vendor.vcd", "running");
    VehicleConfigClient::getInstance().initialize();
    backupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    backupInfo.triggerType = LDD_TRIGGER_TYPE_RESET_KPANIC;
    queue_controller_obj->addQueue(backupInfo, &backupInfo_result);
    snapshot_thread_obj->threadRestart();
    // while (!(snapshot_thread_obj->isBackupCancel()))
    // {
    //   snapshot_thread_obj->backupCancel();
    // }
    sleep(1);
}

TEST_F(SnapshotLogBackupThreadTest, backupCancelDisposal2)
{
    mitsubishielectric::ahu::logdogdaemon::TransferFileInfo info;
    info.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    snapshot_thread_obj->backupCancelDisposal(info);
}

TEST_F(SnapshotLogBackupThreadTest, backupCollectInfo2)
{
    std::string dirPath = "test";
    std::string infoDirName = "test";
    bool isSuccessCapture = false;
    bool isSuccessSerialNo = false;
    snapshot_thread_obj->backupCollectInfo(dirPath, infoDirName,
                                           isSuccessCapture, isSuccessSerialNo);
}

TEST_F(SnapshotLogBackupThreadTest, execDumpsys2)
{
    std::string dirPath = "test";
    snapshot_thread_obj->execDumpsys(dirPath);
}

TEST_F(SnapshotLogBackupThreadTest, backupBlkKmsgLog2)
{
    std::string dirPath = "test";
    stat_stat_fail = 0;
    snapshot_thread_obj->backupBlkKmsgLog(dirPath);
    stat_stat_fail = 1;
}

TEST_F(SnapshotLogBackupThreadTest, setSerialNo2)
{
    std::string copyPath = "test";
    snapshot_thread_obj->setSerialNo(copyPath);
}

TEST_F(SnapshotLogBackupThreadTest, stopAndDeleteThread)
{
    sleep(1);
    snapshot_thread_obj->terminate();
    snapshot_thread_obj->threadAbort();
    snapshot_thread_obj->threadJoin();
    delete snapshot_thread_obj;
    std::cerr << "SnapshotLogBackupThreadTest_1" << std::endl;
}

} // namespace
