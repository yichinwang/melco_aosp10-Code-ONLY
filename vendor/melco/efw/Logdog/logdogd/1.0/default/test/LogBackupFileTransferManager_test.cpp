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

#include "LogBackupFileTransferManager.h"

#include "stat_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_FILE;
using mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_NONE;
using mitsubishielectric::ahu::logdogdaemon::LDD_SEND_DATA_TYPE_SERIAL;
using mitsubishielectric::ahu::logdogdaemon::LogBackupFileTransferManager;
using mitsubishielectric::ahu::logdogdaemon::TransferFileInfo;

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

LogBackupFileTransferManager* filetransfer_obj = nullptr;

class LogBackupFileTransferManagerTest : public ::testing::Test
{
protected:
    TransferFileInfo info;
    std::vector<std::string> filefullPath;

    void SetUp() override
    {
        // set custom logic for system functions
        stat_mock_stat_set(&mock_stat_stat);

        if (filetransfer_obj == nullptr)
        {
            filetransfer_obj = LogBackupFileTransferManager::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        stat_mock_stat_set(nullptr);
    }
};

TEST_F(LogBackupFileTransferManagerTest, logFileTransfer)
{
    std::cerr << "LogBackupFileTransferManagerTest_0" << std::endl;
    info.sendType = LDD_SEND_DATA_TYPE_SERIAL;
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_NONE;
    filetransfer_obj->logFileTransfer(&info);
}

TEST_F(LogBackupFileTransferManagerTest, logFileTransferForFile)
{
    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_STANDARD;
    filetransfer_obj->logFileTransfer(&info);
}

TEST_F(LogBackupFileTransferManagerTest,
    logFileTransferForFileToExternalDevice)
{
    stat_stat_fail = 0;

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
    info.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    info.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    info.extDevPath = "extDevPath";
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
    info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    info.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    info.extDevPath = "extDevPath";
    filetransfer_obj->logFileTransfer(&info);
}

TEST_F(LogBackupFileTransferManagerTest, logFileTransferForFileToEmmc)
{
    filefullPath = { "fullPath1", "fullPath2", "fullPath3" };

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    info.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    info.filefullPath = filefullPath;
    info.extDevPath = "extDevPath";
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    info.triggerType = LDD_TRIGGER_TYPE_GETSCREENCAPTURE;
    info.filefullPath = filefullPath;
    info.extDevPath = "extDevPath";
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    info.triggerType = LDD_TRIGGER_TYPE_GETSCREENCAPTURE;
    info.filefullPath = filefullPath;
    info.extDevPath = "extDevPath";
    info.generationNum = 3;
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    info.triggerType = LDD_TRIGGER_TYPE_GETSCREENCAPTURE;
    info.filefullPath = filefullPath;
    info.extDevPath = "extDevPath";
    info.generationNum = 3;
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    info.triggerType = LDD_TRIGGER_TYPE_GETSCREENCAPTURE;
    info.filefullPath.clear();
    info.extDevPath = "extDevPath";
    info.generationNum = 3;
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    info.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    info.filefullPath = filefullPath;
    info.extDevPath = "extDevPath";
    info.generationNum = 3;
    filetransfer_obj->logFileTransfer(&info);

    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.outputKind = LDD_OUTPUT_KIND_UFS;
    info.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
    info.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    info.filefullPath.clear();
    info.extDevPath = "extDevPath";
    info.generationNum = 3;
    filetransfer_obj->logFileTransfer(&info);
}

TEST_F(LogBackupFileTransferManagerTest, deleteObject)
{
    LogBackupFileTransferManager* tmp = new LogBackupFileTransferManager();
    delete tmp;
    std::cerr << "LogBackupFileTransferManagerTest_1" << std::endl;
}

} // namespace
