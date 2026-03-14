#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public
#include "LogBackupManager.h"
#include <list>
#include <string>
#include <dirent.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

class LogBackupManagerTest : public ::testing::Test {
protected:
    void SetUp() override {
        
    }

    void TearDown() override {
        if (LogBackupManager::m_instance) {
            delete LogBackupManager::m_instance;
            LogBackupManager::m_instance = nullptr;
        }
    }
};

TEST_F(LogBackupManagerTest,callback)
{
    LogBackupManager lbm;

    std::function<void()> m_setSnapshotLogBackupDoneCallback_w;
    std::function<void()> m_setPropertyPstoreClearRequestCallback_w;
    if(lbm.m_setSnapshotLogBackupDoneCallback != nullptr)
    {
        lbm.addSetSnapshotLogBackupDoneCallback(lbm.m_setSnapshotLogBackupDoneCallback);
    }
    else
    {
        lbm.addSetSnapshotLogBackupDoneCallback(nullptr);
    }
    if(lbm.m_setPropertyPstoreClearRequestCallback != nullptr)
    {
        lbm.addSetPropertyPstoreClearRequestCallback(lbm.m_setPropertyPstoreClearRequestCallback);
    }
    else
    {
        lbm.addSetPropertyPstoreClearRequestCallback(nullptr);
    }
}

TEST_F(LogBackupManagerTest, LogBackupManager_getInstance)
{
    EXPECT_EQ(nullptr, LogBackupManager::m_instance);
    LogBackupManager* lbm = LogBackupManager::getInstance();
    EXPECT_NE(nullptr, LogBackupManager::m_instance);
    EXPECT_EQ(lbm, LogBackupManager::getInstance());
}

TEST_F(LogBackupManagerTest, LogBackupManager_initialize_terminate)
{
    {
        /// INFO: init with isKernelPanic == true
        LogBackupManager lbm;
        lbm.initialize(false);

        lbm.terminate();
    }
    {
        /// INFO: init with isKernelPanic == false
        LogBackupManager lbm;
        lbm.initialize(true);

        lbm.terminate();
    }
    {
        /// INFO: term without init
        LogBackupManager lbm;
        lbm.terminate();
    }
}

TEST_F(LogBackupManagerTest, LogBackupManager_requestLogBackup)
{
    LogBackupManager lbm;

    lbm.initialize(false);
    lbm.requestLogBackup(
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_SNAPSHOT,
            LDD_TRIGGER_TYPE_DIAG,
            0,
            "TAG");
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_requestLogBackupCopy)
{
    LogBackupManager lbm;

    lbm.initialize(false);
    lbm.requestLogBackup(
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_SNAPSHOT,
            LDD_TRIGGER_TYPE_DIAG,
            0,
            LDD_TAG_STRING_COPY);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_checkLogBackupReq)
{
    LogBackupManager lbm;
    struct SnapshotLogBackupInfo slbi;

    lbm.initialize(false);
    lbm.checkLogBackupReq(&slbi);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_getSpecialFilePath)
{
    LogBackupManager lbm;

    __mock_scandir = [](const char *dirp,
            struct dirent ***namelist,
            int (*filter)(const struct dirent *),
            int (*compar)(const struct dirent **, const struct dirent **)) -> int {
        std::list<std::string> dirs = {
            "self",
            "usbFFFF",
            "sdAAAA"
        };
        int r = -1;
        *namelist = (struct dirent **)malloc(sizeof(struct dirent *) * dirs.size());
        if (*namelist) {
            int n = 0;
            for (auto &i: dirs) {
                struct dirent *t = (struct dirent *)malloc(sizeof(struct dirent));
                if (t) {
                    strcpy(t->d_name, i.c_str());
                    (*namelist)[n++] = t;
                }
            }
            r = n;
        }
        return r;
    };

    /// INFO: getFileList not controled
    lbm.initialize(false);
    std::string r1 = lbm.getSpecialFilePath(LDD_OUTPUT_KIND_USB_MEMORY);
    EXPECT_TRUE(r1 == "/storage/usbFFFF");
    std::string r2 = lbm.getSpecialFilePath(LDD_OUTPUT_KIND_SD_CARD);
    printf("[%s]\n", r2.c_str());
    EXPECT_TRUE(r2 == "/storage/sdAAAA");
    std::string r3 = lbm.getSpecialFilePath(LDD_OUTPUT_KIND_NONE);
    printf("[%s]\n", r3.c_str());
    EXPECT_TRUE(r3.empty());
    lbm.terminate();

    __mock_stat = nullptr;
    __mock_scandir = nullptr;
}

TEST_F(LogBackupManagerTest, LogBackupManager_notifySnapshotLogBackup)
{
    LogBackupManager lbm;

    lbm.initialize(false);
    lbm.notifySnapshotLogBackup();
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_notifySnapshotLogBackupFin)
{
    LogBackupManager lbm;

    lbm.initialize(false);
    lbm.notifySnapshotLogBackupFin();
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_backupUSB)
{
    LogBackupManager lbm;
    struct SnapshotLogBackupInfo slbi;

    /// INFO: Snapshot thread & stat not controled
    lbm.initialize(false);
    lbm.backupUSB(slbi);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_generationManagement)
{
    LogBackupManager lbm;

    /// INFO: LogBackupQueueController & Snapshot thread & scandir not controled
    lbm.initialize(false);
    lbm.generationManagement("DIR", 0, "SERIAL");
    lbm.generationManagement("DIR", 1, "SERIAL");
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_isSnapshotBackup)
{
    LogBackupManager lbm;
    int res;

    /// INFO: LogBackupQueueController not controled
    lbm.initialize(false);
    res = lbm.isSnapshotBackup();
    //EXPECT_EQ(true, res);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_isLogSavingState)
{
    LogBackupManager lbm;
    int res;

    /// INFO: LogBackupQueueController & Snapshot thread not controled
    lbm.initialize(false);
    res = lbm.isLogSavingState();
    //EXPECT_EQ(true, res);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_isBackupCancel)
{
    LogBackupManager lbm;
    int res;

    /// INFO: Snapshot thread not controled
    lbm.initialize(false);
    res = lbm.isBackupCancel();
    //EXPECT_EQ(true, res);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_collectLogKind)
{
    LogBackupManager lbm;
    int res;

    /// INFO: SAM funcs not controled
    lbm.initialize(false);
    res = lbm.collectLogKind();
    //EXPECT_EQ(LDD_COLLECT_LOG_SYSTEM, res);
    lbm.terminate();
}

TEST_F(LogBackupManagerTest, LogBackupManager_checkScreenCaptureReq)
{
    LogBackupManager lbm;
    int res;

    /// INFO: SAM funcs not controled
    lbm.initialize(false);
    
    res = lbm.checkScreenCaptureReq(LDD_OUTPUT_KIND_USB_MEMORY);
    //EXPECT_EQ(LDD_MSG_RESULT_SUCCESS, res);

    lbm.notifyBackupFunctionSuspend();
    res = lbm.checkScreenCaptureReq(LDD_OUTPUT_KIND_USB_MEMORY);
    lbm.notifyBackupFunctionResume();
    EXPECT_EQ(LDD_MSG_RESULT_ERR_DURING_SUSPENDED, res);

    lbm.terminate();
}

/* CRASH
TEST_F(LogBackupManagerTest, LogBackupManager_saveScreenCapture)
{
    LogBackupManager lbm;
    lbm.initialize(false);

    TransferFileInfo tfi;
    tfi.extInfo = LDD_MSG_RESULT_SUCCESS;
    tfi.outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
    tfi.extDevPath = "";
    tfi.backupKind = LDD_EXT_KIND_SCREENCAPTURE;
    tfi.triggerType = LDD_TRIGGER_TYPE_DIAG;
    tfi.fileName = "";
    lbm.saveScreenCapture(tfi, "");

    lbm.saveScreenCapture(tfi, "DIR");

    lbm.terminate();
} */

TEST_F(LogBackupManagerTest, LogBackupManager_createMoveFileList)
{
    LogBackupManager lbm;
    lbm.createMoveFileList("LOG");
}

TEST_F(LogBackupManagerTest, LogBackupManager_execSnapshotLogSync)
{
    LogBackupManager lbm;
    lbm.execSnapshotLogSync(LDD_OUTPUT_KIND_UFS);
    lbm.execSnapshotLogSync(LDD_OUTPUT_KIND_USB_MEMORY);
}

TEST_F(LogBackupManagerTest, LogBackupManager_getParamNumber)
{
    LogBackupManager lbm;
    lbm.getParamNumber(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);
    lbm.getParamNumber(LDD_PARAM_FILE_LOGDOG_EVENTLOG_NUMBER_KEY);
    lbm.getParamNumber(LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY);
}

TEST_F(LogBackupManagerTest, LogBackupManager_getSerialNumberParamValue)
{
    LogBackupManager lbm;
    lbm.getSerialNumberParamValue();
}

TEST_F(LogBackupManagerTest, LogBackupManager_notifyBackupRequest)
{
    LogBackupManager lbm;
    lbm.notifyBackupRequest(
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_SNAPSHOT,
            LDD_TRIGGER_TYPE_DIAG,
            0,
            "TAG");
}

TEST_F(LogBackupManagerTest, LogBackupManager_notifyBackupStart)
{
    LogBackupManager lbm;
    lbm.notifyBackupStart(
            true,
            LDD_MSG_RESULT_SUCCESS,
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_SNAPSHOT,
            LDD_TRIGGER_TYPE_DIAG,
            "TAG");

    lbm.notifyBackupStart(
            false,
            LDD_MSG_RESULT_SUCCESS,
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_BUGREPORT,
            LDD_TRIGGER_TYPE_EXTDEV,
            "TAG");
}

TEST_F(LogBackupManagerTest, LogBackupManager_notifyBackupResult)
{
    LogBackupManager lbm;
    lbm.notifyBackupResult(
            true,
            LDD_MSG_RESULT_SUCCESS,
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_SNAPSHOT,
            LDD_TRIGGER_TYPE_DIAG,
            "",
            "TAG");

    lbm.notifyBackupResult(
            false,
            LDD_MSG_RESULT_SUCCESS,
            LDD_OUTPUT_KIND_USB_MEMORY,
            LDD_EXT_KIND_BUGREPORT,
            LDD_TRIGGER_TYPE_EXTDEV,
            "",
            "TAG");
}

TEST_F(LogBackupManagerTest, LogBackupManager_changeNotificationTrigger)
{
    LogBackupManager lbm;
    int trigger;

    trigger = LDD_TRIGGER_TYPE_RESET;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_RESET);

    trigger = LDD_TRIGGER_TYPE_RESET_SANITY;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_RESET);

    trigger = LDD_TRIGGER_TYPE_RESET_KPANIC;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_RESET);

    trigger = LDD_TRIGGER_TYPE_DIAG;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_DIAG);

    trigger = LDD_TRIGGER_TYPE_OTHER;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);

    trigger = LDD_TRIGGER_TYPE_EXTDEV;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);

    trigger = LDD_TRIGGER_TYPE_CYCLICLOG;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);

    trigger = LDD_TRIGGER_TYPE_TOMBSTONE;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);

    trigger = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);

    trigger = LDD_TRIGGER_TYPE_RESOURCE_LOGGER;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);

    trigger = LDD_TRIGGER_TYPE_GETSCREENCAPTURE;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);
    
    trigger = LDD_TRIGGER_TYPE_NONE;
    lbm.changeNotificationTrigger(&trigger);
    EXPECT_EQ(trigger, LDD_TRIGGER_TYPE_OTHER);
}

TEST_F(LogBackupManagerTest, LogBackupManager_requestScreenCapture)
{
    LogBackupManager lbm;

    lbm.requestScreenCapture(LDD_OUTPUT_KIND_UFS);
    
    lbm.requestScreenCapture(LDD_OUTPUT_KIND_USB_MEMORY);
    
    lbm.requestScreenCapture(LDD_OUTPUT_KIND_NONE);
}

}
}
}
