/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <unistd.h>
#include <fstream>
#include <iostream>
#include <android-base/properties.h>

#include "SnapshotLogBackupThread.h"
#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "cutils/properties.h"
#include "ConfigFileManager.h"
#include "EventLogWriteThread.h"
#include "logdogd.h"
#include "GetsslogManagerThread.h"
#include "LogcatManager.h"
#include "LogdogSerialManagerThread.h"
#include "CollectInfoManagerThread.h"
#include "externalif/VehicleConfigClient.h"
#include "KmsgLogWriteThread.h"

#include "Error.h"
#include "android/hardware/boot/1.0/IBootControl.h"



namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

const std::string SCREEN_CAPTURE_PREFIX = "screencapture_";
const std::string SERIALNO_FILE = "serialno";
const int LDD_BUGREPORT_DELAY_MAX = 120 * 1000; 



const std::vector<std::pair<std::string, std::string>> BUILD_PARAMETER_LIST =
{
    {"VERSION.RELEASE", "ro.build.version.release"},
    {"VERSION.SDK", "ro.build.version.sdk"},
    {"VERSION.INCREMENTAL", "ro.build.version.incremental"},
    {"BOARD", "ro.product.board"},
    {"BRAND", "ro.product.brand"},
    {"SUPPORTED_ABIS", "ro.product.cpu.abilist"},
    {"SUPPORTED_32_BIT_ABIS", "ro.product.cpu.abilist32"},
    {"SUPPORTED_64_BIT_ABIS", "ro.product.cpu.abilist64"},
    {"DEVICE", "ro.product.device"},
    {"FINGERPRINT", "ro.build.fingerprint"},
    {"HARDWARE", "ro.hardware"},
    {"HOST", "ro.build.host"},
    {"ID", "ro.build.id"},
    {"MANUFACTURER", "ro.product.manufacturer"},
    {"MODEL", "ro.product.model"},
    {"PRODUCT", "ro.product.name"},
    {"TAGS", "ro.build.tags"},
    {"TIME", "ro.build.date.utc"},
    {"TYPE", "ro.build.type"},
    {"USER", "ro.build.user"},
    {"VERSION.SECURITY_PATCH", "ro.build.version.security_patch"},
    {"VERSION.BASE_OS", "ro.build.version.base_os"},
    {"BOOTLOADER", "ro.bootloader"},
    {"PROPERTY_BASEBAND_VERSION", "vendor.logdog.gsm.version.baseband"},
    {"DISPLAY", "ro.build.display.id"},
    {"VERSION.PREVIEW_SDK_INT", "ro.build.version.preview_sdk"},
    {"VERSION.CODENAME", "ro.build.version.codename"},
    {"VERSION.ALL_CODENAMES", "vendor.logdog.ro.build.version.all_codenames"},
    {"IS_TREBLE_ENABLED", "vendor.logdog.ro.treble.enabled"},
    {"IS_DEBUGGABLE", "ro.debuggable"},
    {"IS_ENG", "\"eng\".equals(TYPE)"},
    {"IS_USERDEBUG", "\"userdebug\".equals(TYPE)"},
    {"IS_USER", "\"user\".equals(TYPE)"},
    {"IS_CONTAINER", "vendor.logdog.ro.boot.container"},
    {"PERMISSIONS_REVIEW_REQUIRED", "vendor.logdog.ro.permission_review_required"},
    {"getSerial()", "ro.serialno"},
};


const std::map<std::string, bool> SW_VERSION_KEYS =
{
    {"MCPU_VERSION_A", false},
    {"MCPU_VERSION_B", false},
    {"VCPU_VERSION"  , false},
    {"UPDATE_PKG_VERSION", true},
};


const std::vector<std::string> SW_PROPERTY_KEYS =
{
    "ro.vendor.build.fingerprint",
    "vendor.logdog.ro.build.flavor",
    "ro.boot.verifiedbootstate",
    "ro.boot.veritymode",
    "ro.boot.selinux",
    "ro.build.version.security_patch",
    "ro.vendor.build.date",
};

/**
 * Constructor
 */
SnapshotLogBackupThread::SnapshotLogBackupThread()
 : m_fcopyTh(nullptr),
   m_vcCollectTh(nullptr),
   m_bugreportStoppedTh(nullptr),
   m_requestNo(-1),
   m_execNotifyBackupToService(false),
   m_backupCancel(false),
   m_tmpDirPath(""),
   m_serialNo("")
{
}

/**
 * Destructor
 */
SnapshotLogBackupThread::~SnapshotLogBackupThread()
{
}

void SnapshotLogBackupThread::terminate()
{
}

void SnapshotLogBackupThread::initialize()
{
    
    m_generationNum = ConfigFileManager::getInstance().getLogdogConfig()->getDirectoryNum();
    m_deviceLocation = ConfigFileManager::getInstance().getLogdogConfig()->getDeviceLocation();

    LDD_INFO_LOG("[%s(%d)] Generation [Snapshot:%d]", __FUNCTION__, __LINE__, m_generationNum);
}

void SnapshotLogBackupThread::setLogBackupInfo(struct SnapshotLogBackupInfo logBackupInfo)
{
    m_logBackupInfo = logBackupInfo;
}

void SnapshotLogBackupThread::backupCancel()
{
    if (isRunning())
    {
        LDD_INFO_LOG("[%s(%d)] backup canceling start!", __FUNCTION__, __LINE__);
        m_backupCancel = true;

        
        if (m_fcopyTh)
        {
            m_fcopyTh->threadAbort();
        }

        
        if (m_vcCollectTh)
        {
            m_vcCollectTh->threadAbort();
        }

        
        if (m_bugreportStoppedTh)
        {
            m_bugreportStoppedTh->threadAbort();
        }

        
        if (m_requestNo != -1)
        {
            CollectInfoManagerThread::getInstance()->threadAbortCollectInfoAcquire(m_requestNo);
        }
    }
}

bool SnapshotLogBackupThread::isBackupTrigger()
{
    
    return LogBackupManager::getInstance()->isSnapshotBackup();
}


bool SnapshotLogBackupThread::logBackupExecute()
{
    m_backupCancel = false;
    TransferFileInfo info;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_INFO_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s, extDevPath:%s, moveType:%s]",
        __FUNCTION__, __LINE__,
        m_logBackupInfo.outputKind,
        m_logBackupInfo.backupKind,
        m_logBackupInfo.triggerType,
        m_logBackupInfo.priority,
        m_logBackupInfo.tagString.c_str(),
        m_logBackupInfo.extDevPath.c_str(),
        m_logBackupInfo.moveType == LDD_MOVE_TYPE_MOVE ? "MOVE" : LDD_TAG_STRING_COPY.c_str());


    info.extInfo = LDD_MSG_RESULT_SUCCESS;
    info.outputKind = m_logBackupInfo.outputKind;
    info.backupKind = m_logBackupInfo.backupKind;
    info.triggerType = m_logBackupInfo.triggerType;
    info.fileName = "";
    info.tagString = m_logBackupInfo.tagString;

    if (m_logBackupInfo.backupKind == LDD_EXT_KIND_SNAPSHOT)
    {
        
        bool result = execSnapshot(info);

        
        if (m_execNotifyBackupToService)
        {
            LogBackupManager::getInstance()->notifyBackupResult(result,
                                                            info.extInfo,
                                                            info.outputKind,
                                                            info.backupKind,
                                                            info.triggerType,
                                                            info.fileName,
                                                            info.tagString);
            m_execNotifyBackupToService = false;
        }
        else
        {
            
            LogBackupManager::getInstance()->notifyBackupStart(false,
                                                               LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                               m_logBackupInfo.outputKind,
                                                               m_logBackupInfo.backupKind,
                                                               m_logBackupInfo.triggerType,
                                                               m_logBackupInfo.tagString);
        }
    }
    else if (m_logBackupInfo.backupKind == LDD_EXT_KIND_LOGGET)
    {
        LogBackupManager::getInstance()->notifyBackupStart(true,
                                                       LDD_MSG_RESULT_ERR_SCREENSHOT_FAILED,
                                                       m_logBackupInfo.outputKind,
                                                       m_logBackupInfo.backupKind,
                                                       m_logBackupInfo.triggerType,
                                                       m_logBackupInfo.tagString);

        if (SamFunctionController::getInstance().isSamFunction())
        {
            LogBackupManager::getInstance()->backupUSB(m_logBackupInfo);
        }
        else
        {
            LogBackupManager::getInstance()->notifyBackupResult(false,
                                                          LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                          m_logBackupInfo.outputKind,
                                                          m_logBackupInfo.backupKind,
                                                          m_logBackupInfo.triggerType,
                                                          "",
                                                          m_logBackupInfo.tagString,
                                                          true);
        }
    }
    else if (m_logBackupInfo.backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET)
    {
        
        bool result = execSnapshot(info);
        bool isBackupSkipped = !SamFunctionController::getInstance().isSamFunction();

        if (m_execNotifyBackupToService)
        {
            LogBackupManager::getInstance()->notifyBackupResult(result,
                                                            info.extInfo,
                                                            info.outputKind,
                                                            info.backupKind,
                                                            info.triggerType,
                                                            info.fileName,
                                                            info.tagString,
                                                            isBackupSkipped);

            
            usleep(100 * 1000);

            if (!isBackupSkipped) {
                LogBackupManager::getInstance()->backupUSB(m_logBackupInfo);
            }

            m_execNotifyBackupToService = false;
        }
        else
        {
            
            LogBackupManager::getInstance()->notifyBackupStart(false,
                                                               LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                               m_logBackupInfo.outputKind,
                                                               m_logBackupInfo.backupKind,
                                                               m_logBackupInfo.triggerType,
                                                               m_logBackupInfo.tagString);
        }
    }
    else if (m_logBackupInfo.backupKind == LDD_EXT_KIND_PERIODIC)
    {
        bool result = execSnapshot(info);
        if (m_execNotifyBackupToService)
        {
            LogBackupManager::getInstance()->notifyBackupResult(result,
                                                            info.extInfo,
                                                            info.outputKind,
                                                            info.backupKind,
                                                            info.triggerType,
                                                            info.fileName,
                                                            info.tagString);
            m_execNotifyBackupToService = false;
        }
        else
        {
            LogBackupManager::getInstance()->notifyBackupStart(false,
                                                               LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                               m_logBackupInfo.outputKind,
                                                               m_logBackupInfo.backupKind,
                                                               m_logBackupInfo.triggerType,
                                                               m_logBackupInfo.tagString);
        }
    }
    else if (m_logBackupInfo.backupKind == LDD_EXT_KIND_BUGREPORT)
    {
        
        LDD_INFO_LOG("[%s(%d)] Get Bugreport.", __FUNCTION__, __LINE__);
        execBugreport(info);
    }
    else if (m_logBackupInfo.backupKind == LDD_EXT_KIND_SCREENCAPTURE)
    {
        LDD_INFO_LOG("[%s(%d)] Get Screencapture", __FUNCTION__, __LINE__);
        LogBackupManager::getInstance()->requestScreenCapture(m_logBackupInfo.outputKind);
    }
    else
    {
        LDD_ERROR_LOG("[%s(%d)] Backup kind abnormality request(%d).", __FUNCTION__, __LINE__, m_logBackupInfo.backupKind);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return true;
}


#define LDD_CHECK_BACKUP_CANCEL(isBackupCancel) \
if (isBackupCancel) { \
    LDD_INFO_LOG("[%s(%d)] Backup cancel!", __FUNCTION__, __LINE__); \
    backupCancelDisposal(info); \
    return result; \
}

void SnapshotLogBackupThread::backupCancelDisposal(TransferFileInfo& info)
{
    info.extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;

    if (info.triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND)
    {
        
        GetsslogManagerThread::getInstance().setResultToCommand(LDD_GETSSLOG_CANCEL);
    }
}







bool SnapshotLogBackupThread::execSnapshot(TransferFileInfo& info)
{
    bool result = false;
    std::string tmpFileName;
    std::string serialNumber = "";
    std::string timeString = "";
    std::string tmpDirPath = "";
    std::string infoDirName = "";
    std::string tmpFilePath = "";

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    serialNumber = LogBackupManager::getInstance()->getParamNumber(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);

    
    timeString = CommandUtil::getCurrentTimeString();

    
    if (m_logBackupInfo.tagString.empty())
    {
        tmpFileName = m_deviceLocation + serialNumber + "_" + timeString;
    }
    else
    {
        tmpFileName = m_deviceLocation + serialNumber + "_" + timeString + "_" + m_logBackupInfo.tagString;
    }

    
    tmpDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName + "/" + tmpFileName;

    LDD_DEBUG_LOG("[%s(%d)] Backup Volatile Memory.", __FUNCTION__, __LINE__);


    CommandUtil::createDirectory(tmpDirPath, LOGDOGD_GRP);
    m_tmpDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName;


    bool collectLogKind = LogBackupManager::getInstance()->collectLogKind() == LDD_COLLECT_LOG_ALL;
    bool isShipment = ShipmentLog::isShipmentRequest(&m_logBackupInfo);

    if (collectLogKind || isShipment)
    {
        
        
        backupLogTime();

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        
        LDD_INFO_LOG("[%s(%d)] Backup Screen Capture , System Resource Info and SerialNo start.", __FUNCTION__, __LINE__);
        
        int m_requestNo = CollectInfoManagerThread::getInstance()->setAcquireRequest(LDD_OUTPUT_KIND_NONE,
                            collectLogKind ? LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT : LDD_COLLECTINFO_REQUEST_KIND_SHIPMENT);
        
        infoDirName = CollectInfoManagerThread::getInstance()->threadJoinCollectInfoAcquire(m_requestNo);

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        bool retCapture = false;
        bool retSerialNo = false;
        bool retCollectInfo = backupCollectInfo(tmpDirPath, infoDirName, retCapture, retSerialNo);

        int extInfoStart = LDD_MSG_RESULT_SUCCESS;
        if (retCapture == false)
        {
            
            LDD_ERROR_LOG("[%s(%d)] Screen Capture failed.", __FUNCTION__, __LINE__);
            extInfoStart = LDD_MSG_RESULT_ERR_SCREENSHOT_FAILED;
        }
        if (retCollectInfo == false)
        {
            
            LDD_WARN_LOG("[%s(%d)] System Reource failed.", __FUNCTION__, __LINE__);
        }
        if (retSerialNo == false)
        {
            
            LDD_WARN_LOG("[%s(%d)] SerialNo failed.", __FUNCTION__, __LINE__);
        }

        LDD_INFO_LOG("[%s(%d)] Backup Screen Capture , System Resource Info and SerialNo end.", __FUNCTION__, __LINE__);

        
        LogBackupManager::getInstance()->notifyBackupStart(true,
                                                           extInfoStart,
                                                           m_logBackupInfo.outputKind,
                                                           m_logBackupInfo.backupKind,
                                                           m_logBackupInfo.triggerType,
                                                           m_logBackupInfo.tagString);
        m_execNotifyBackupToService = true;

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        
        int copyTimeout = 0; 
        m_fcopyTh = new FileCopyThread(LDD_VOLATILE_MEMORY_PATH, tmpDirPath, copyTimeout);
        m_fcopyTh->threadStart();

        
        int vcCollectTimeout = 0; 
        m_vcCollectTh = new VehicleConfigCollectionThread(tmpDirPath, vcCollectTimeout);
        m_vcCollectTh->threadStart();

        if (ConfigFileManager::getInstance().getLogdogConfig()->getDumpsysBackupEnabled())
        {
#if 0 
            
            LDD_INFO_LOG("[%s(%d)] Backup Dumpsys.", __FUNCTION__, __LINE__);
            execDumpsys(tmpDirPath);
#endif
        }

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        LDD_INFO_LOG("[%s(%d)] Backup BT raw log.", __FUNCTION__, __LINE__);
        backupBTRawLog(tmpDirPath);

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel());

        if (collectLogKind)
        {
            backupWFRawLog(tmpDirPath);
            LDD_CHECK_BACKUP_CANCEL(isBackupCancel());
        }


        LDD_INFO_LOG("[%s(%d)] Backup Build Parameters.", __FUNCTION__, __LINE__);
        backupBuildParameters(tmpDirPath);

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        
        LDD_INFO_LOG("[%s(%d)] Backup S/W version.", __FUNCTION__, __LINE__);
        backupSWVersion(tmpDirPath);

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        
        LDD_INFO_LOG("[%s(%d)] Backup process list.", __FUNCTION__, __LINE__);
        backupProcessList(tmpDirPath);

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

        
        LDD_INFO_LOG("[%s(%d)] Backup /sys/devices/soc0/images file.", __FUNCTION__, __LINE__);
        backupSysDevicesSoc0Images(tmpDirPath);

        LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 
    }
    else
    {
        
        
        LogBackupManager::getInstance()->notifyBackupStart(true,
                                                           LDD_MSG_RESULT_ERR_SCREENSHOT_FAILED,
                                                           m_logBackupInfo.outputKind,
                                                           m_logBackupInfo.backupKind,
                                                           m_logBackupInfo.triggerType,
                                                           m_logBackupInfo.tagString);
        m_execNotifyBackupToService = true;
    }

    
    
    if (m_logBackupInfo.triggerType == LDD_TRIGGER_TYPE_RESET_KPANIC)
    {
        LDD_INFO_LOG("[%s(%d)] Backup pstore.", __FUNCTION__, __LINE__);
        backupPstoreFile(tmpDirPath);
    }

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    
    if (ConfigFileManager::getInstance().getLogdogConfig()->getLogdogSerialLogBackupEnabled() != 0)
    {
        LDD_INFO_LOG("[%s(%d)] Backup Logdog Serial Log.", __FUNCTION__, __LINE__);
        bool ret = backupLogdogSerialLog(tmpDirPath);
        if (!ret)
        {
            LDD_ERROR_LOG("[%s(%d)] Backup Logdog Serial Log error.", __FUNCTION__, __LINE__);
        }
    }

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    
    LDD_INFO_LOG("[%s(%d)] Backup EventLog.", __FUNCTION__, __LINE__);
    backupEventLog(tmpDirPath);

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    
    LDD_INFO_LOG("[%s(%d)] Backup kmsg log.", __FUNCTION__, __LINE__);
    backupKmsgLog(tmpDirPath);

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    if (m_logBackupInfo.tagString == LDD_TAG_STRING_RESET_AFTER_SANITY)
    {
        LDD_INFO_LOG("[%s(%d)] Try backup blk-kmsg-dumper log.", __FUNCTION__, __LINE__);
        backupBlkKmsgLog(tmpDirPath);
    }

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel());

    if (ConfigFileManager::getInstance().getLogdogConfig()->getLogcatLogBackupEnabled() != 0)
    {
        LDD_INFO_LOG("[%s(%d)] Backup Logcat.", __FUNCTION__, __LINE__);
        LogcatManager::getInstance().collectFile(tmpDirPath);
    }

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    if (m_fcopyTh)
    {
        
        LDD_DEBUG_LOG("[%s(%d)] File Copy Thread Join Start!.", __FUNCTION__, __LINE__);
        m_fcopyTh->threadJoin();
        delete m_fcopyTh;
        m_fcopyTh = nullptr;
        LDD_DEBUG_LOG("[%s(%d)] File Copy Thread Join Finish!.", __FUNCTION__, __LINE__);
    }

    if (m_vcCollectTh)
    {
        
        LDD_DEBUG_LOG("[%s(%d)] Vehicle Config Collection Thread Join Start!.", __FUNCTION__, __LINE__);
        m_vcCollectTh->threadJoin();
        delete m_vcCollectTh;
        m_vcCollectTh = nullptr;
        LDD_DEBUG_LOG("[%s(%d)] Vehicle Config Collection Thread Join Finish!.", __FUNCTION__, __LINE__);
    }

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    LDD_INFO_LOG("[%s(%d)] Snapshot Log Compress[%s].", __FUNCTION__, __LINE__, tmpDirPath.c_str());
    CommandUtil::compressDirectory(LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName, tmpFileName);

    
    CommandUtil::deleteFile(tmpDirPath);

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    
    std::vector<std::string> tmpMoveFilePath = LogBackupManager::getInstance()->createMoveFileList(tmpFileName);

    LDD_CHECK_BACKUP_CANCEL(isBackupCancel()); 

    
    info.fileName = tmpFileName; 
    info.filefullPath = tmpMoveFilePath; 
    info.generationNum = m_generationNum;
    info.serialNumber = serialNumber;
    info.sendType = LDD_SEND_DATA_TYPE_FILE;
    info.extDevPath = m_logBackupInfo.extDevPath;

    
    result = LogBackupFileTransferManager::getInstance()->logFileTransfer(&info);

    if (result != true)
    {
        
        info.fileName = "";
    }
    else
    {
        
        LogBackupManager::getInstance()->execSnapshotLogSync(info.outputKind);
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, result);

    return result;
}

void SnapshotLogBackupThread::execBugreport(TransferFileInfo& info)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    android::base::SetProperty(LDD_LOGDOG_BUGREPORT_PROPERTY, "running");
    LDD_INFO_LOG("[%s(%d)] bugreport start (%s=%s).", __FUNCTION__, __LINE__, LDD_LOGDOG_BUGREPORT_PROPERTY.c_str(), android::base::GetProperty(LDD_LOGDOG_BUGREPORT_PROPERTY, "unkown").c_str());

    
    
    
    LogBackupManager::getInstance()->notifyBackupStart(true,
                                                        LDD_MSG_RESULT_ERR_SCREENSHOT_FAILED,
                                                        info.outputKind,
                                                        info.backupKind,
                                                        info.triggerType,
                                                        info.tagString);

    
    m_bugreportStoppedTh = new BugreportStoppedTimeoutThread(LDD_BUGREPORT_DELAY_MAX); 
    m_bugreportStoppedTh->threadStart();
    m_bugreportStoppedTh->threadJoin();

    
    std::string resultStr = m_bugreportStoppedTh->getExecResult();
    LDD_INFO_LOG("[%s(%d)] bugreport end (%s=%s).", __FUNCTION__, __LINE__, LDD_LOGDOG_BUGREPORT_PROPERTY.c_str(), android::base::GetProperty(LDD_LOGDOG_BUGREPORT_PROPERTY, "unkown").c_str());

    delete m_bugreportStoppedTh;
    m_bugreportStoppedTh = nullptr;

    
    if (resultStr == LDD_THREAD_EXEC_RESULT_SUCCESS)
    {
        
        std::string tmpDirPath;
        std::string tmpFileName;

        
        std::string serialNumber = LogBackupManager::getInstance()->getParamNumber(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);

        
        std::string timeString = CommandUtil::getCurrentTimeString();

        
        tmpFileName = m_deviceLocation + serialNumber + "_" + timeString + "_" + info.tagString;

        
        tmpDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName + "/" + tmpFileName;

        
        bool resultFileTransfer = false;

        
        std::string device_name = android::base::GetProperty("ro.product.name", "UNKNOWN_DEVICE");
        std::string build_id    = android::base::GetProperty("ro.build.id",     "UNKNOWN_BUILD");
        std::string bugreportFileName = "bugreport-" + device_name + "-" + build_id + "-undated";

        
        std::string tmpFilePath = LDD_BUGREPORT_PATH + "/" + bugreportFileName + LDD_BUGREPORT_EXTENSION;
        std::ifstream ifs(tmpFilePath);
        bool bugreportExists = ifs.is_open();
        if (bugreportExists)
        {

            CommandUtil::createDirectory(tmpDirPath, LOGDOGD_GRP);
            m_tmpDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName;

            
            
            CommandUtil::moveFile("\"" + tmpFilePath + "\"", tmpDirPath);
            LDD_INFO_LOG("[%s(%d)] Move File[%s->%s].", __FUNCTION__, __LINE__, tmpFilePath.c_str(), tmpDirPath.c_str());

            LDD_INFO_LOG("[%s(%d)] Bugreport Compress[%s].", __FUNCTION__, __LINE__, tmpDirPath.c_str());
            CommandUtil::compressDirectory(LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName, tmpFileName);
            LDD_DEBUG_LOG("[%s(%d)] end Bugreport Compress[%s].", __FUNCTION__, __LINE__, tmpDirPath.c_str());

            
            CommandUtil::deleteFile(tmpDirPath);

            
            std::vector<std::string> tmpMoveFilePath = LogBackupManager::getInstance()->createMoveFileList(tmpFileName);

            info.fileName = tmpFileName; 
            info.filefullPath = tmpMoveFilePath; 
            info.sendType = LDD_SEND_DATA_TYPE_FILE;
            info.extDevPath = m_logBackupInfo.extDevPath;

            
            resultFileTransfer = LogBackupFileTransferManager::getInstance()->logFileTransfer(&info);
        }
        else
        {
            LDD_ERROR_LOG("[%s(%d)] bugreport file is not found![%s].", __FUNCTION__, __LINE__, tmpFilePath.c_str());
            info.extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
        }

        LDD_INFO_LOG("[%s(%d)] bugreport end(%d).", __FUNCTION__, __LINE__, resultFileTransfer);

        std::string resultFileame = "";
        if (resultFileTransfer) 
        {
            resultFileame = info.fileName;
        }

        
        LogBackupManager::getInstance()->notifyBackupResult(resultFileTransfer,
                                                            info.extInfo,
                                                            info.outputKind,
                                                            info.backupKind,
                                                            info.triggerType,
                                                            resultFileame,
                                                            info.tagString);
    }
    else
    {
        
        
        LogBackupManager::getInstance()->notifyBackupResult(false,
                                                            LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                            info.outputKind,
                                                            info.backupKind,
                                                            info.triggerType,
                                                            "",
                                                            info.tagString);
    }


    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

/**
 * Backup screen capture and system information
 *
 * @param[in] dirPath
 * @param[in] infoDirName
 * @param[out] isSuccessCapture - true: Screen capture file acquisition success, false: Screen capture file acquisition failure
 * @param[out] isSuccessSerialNo - true: SerialNo acquisition success, false: SerialNo acquisition success failure
 * @return true: backup screen capture success, false: backup screen capture failure
 */
bool SnapshotLogBackupThread::backupCollectInfo(std::string dirPath, std::string infoDirName, bool& isSuccessCapture, bool& isSuccessSerialNo)
{
    bool ret = false;
    isSuccessCapture = false;
    isSuccessSerialNo = false;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    if (infoDirName.empty())
    {
        LDD_DEBUG_LOG("[%s(%d)] Collect information directory name empty.", __FUNCTION__, __LINE__);
    }
    else
    {
        
        std::string infoPath = LDD_VOLATILE_MEMORY_COLLECTINFO_PATH + "/" + infoDirName;

        
        
        std::string copyPath = infoPath + "/" + SERIALNO_FILE;
        isSuccessSerialNo = setSerialNo(copyPath);

        std::vector<std::string> collectInfoList;
        CommandUtil::getFileList(infoPath, collectInfoList);

        LDD_DEBUG_LOG("[%s(%d)] Collect information List Num:%d.", __FUNCTION__, __LINE__, static_cast<int>(collectInfoList.size()));

        for (unsigned long i = 0 ; i < collectInfoList.size() ; i++)
        {
            copyPath = infoPath + "/" + collectInfoList[i];
            LDD_INFO_LOG("[%s(%d)] copyPath[%s].", __FUNCTION__, __LINE__, copyPath.c_str());

            
            CommandUtil::copyFile(copyPath, dirPath);
            if ((isSuccessCapture == false) && (StringUtil::startsWith(collectInfoList[i], SCREEN_CAPTURE_PREFIX)))
            {
                LDD_INFO_LOG("[%s(%d)] ScreenCapture File[%s -> %s].", __FUNCTION__, __LINE__, copyPath.c_str(), dirPath.c_str());
                isSuccessCapture = true;
            }
        }

        
        LDD_DEBUG_LOG("[%s(%d)] Delete Collect infomation temp Directory.[%s]", __FUNCTION__, __LINE__, infoPath.c_str());
        CommandUtil::deleteFile(infoPath);
        ret = true;
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

void SnapshotLogBackupThread::execDumpsys(std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::vector<std::string> outputList;
    CommandUtil::getMemoryStatus(outputList);

    std::string filePath = dirPath + "/" + "dumpsys.log";
    LDD_INFO_LOG("[%s(%d)] Dumpsys File[%s].", __FUNCTION__, __LINE__, filePath.c_str());

    FILE* fp_w = CommandUtil::openFile(filePath, "w");

    if (fp_w != nullptr)
    {
        for (unsigned long i = 0 ; i < outputList.size() ; i++)
        {
            CommandUtil::writeFile(fp_w, (void*)outputList[i].c_str(), outputList[i].length());
            LDD_DEBUG_LOG("[%s(%d)] meminfo:%s.", __FUNCTION__, __LINE__, outputList[i].c_str());
        }

        CommandUtil::closeFile(fp_w);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void SnapshotLogBackupThread::threadPostProcess()
{
    if (m_fcopyTh)
    {
        
        LDD_INFO_LOG("[%s(%d)] delete File Copy Thread.", __FUNCTION__, __LINE__);
        m_fcopyTh->threadJoin();
        delete m_fcopyTh;
        m_fcopyTh = nullptr;
    }

    if (m_vcCollectTh)
    {
        
        LDD_INFO_LOG("[%s(%d)] delete Vehicle Config Collection Thread.", __FUNCTION__, __LINE__);
        m_vcCollectTh->threadJoin();
        delete m_vcCollectTh;
        m_vcCollectTh = nullptr;
    }

    if (m_bugreportStoppedTh)
    {
        
        LDD_INFO_LOG("[%s(%d)] delete bugreport comp timeout Thread.", __FUNCTION__, __LINE__);
        m_bugreportStoppedTh->threadJoin();
        delete m_bugreportStoppedTh;
        m_bugreportStoppedTh = nullptr;
    }


    
    CommandUtil::deleteFile(m_tmpDirPath);

    LDD_DEBUG_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s, extDevPath:%s]",
        __FUNCTION__, __LINE__,
        m_logBackupInfo.outputKind,
        m_logBackupInfo.backupKind,
        m_logBackupInfo.triggerType,
        m_logBackupInfo.priority,
        m_logBackupInfo.tagString.c_str(),
        m_logBackupInfo.extDevPath.c_str());

    
    LogBackupManager::getInstance()->notifySnapshotLogBackupFin();
}

void SnapshotLogBackupThread::backupLogTime()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    std::string srcFilePath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + LDD_LOGTIMEDAT_FILE_NAME;
    
    std::string dstFilePath = LDD_VOLATILE_MEMORY_PATH + "/" + LDD_LOGTIMEDAT_FILE_NAME;

    
    struct stat s;
    int ret_stat = stat(srcFilePath.c_str(), &s);
    if (ret_stat == 0)
    {
        LDD_DEBUG_LOG("[%s] find LOGTIMEDAT.", __FUNCTION__);
        
        CommandUtil::moveFile(srcFilePath, dstFilePath);

        LDD_INFO_LOG("[%s] Move File[%s -> %s].", __FUNCTION__, srcFilePath.c_str(), dstFilePath.c_str());
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool SnapshotLogBackupThread::backupLogdogSerialLog(std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    
    auto logDefTable = ConfigFileManager::getInstance().getSerialLogDefTable();
    const int count = logDefTable->getRecordSize();
    for (int i = 0; i < count; ++i)
    {
        int fid = 0;

        if (logDefTable->getFuncID(i, &fid) == 0
            && logDefTable->isBackupEnabled(fid)
            && LogdogSerialManagerThread::getInstance().backupLogdogSerialLog(dirPath, logDefTable->getBuffId(fid)) != 0)
        {
            LDD_ERROR_LOG("[%s(%d)] getLogdogSerialLog error.", __FUNCTION__, __LINE__);
            return false;
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return true;
}

void SnapshotLogBackupThread::backupBTRawLog(std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::vector<std::string> logList;
    CommandUtil::getFileList(LDD_BT_RAW_LOG_DIR_PATH, logList);

    LDD_DEBUG_LOG("[%s(%d)] BT raw log list Directory Num:%d.", __FUNCTION__, __LINE__, static_cast<int>(logList.size()));

    if (logList.size() != 0)
    {
        std::string copyDir = dirPath + "/" + LDD_HCI_COMMAND_LOG_DIR_NAME;
        CommandUtil::copyFile(LDD_BT_RAW_LOG_DIR_PATH, copyDir);

        LDD_INFO_LOG("[%s(%d)] BT raw log directory copy[%s -> %s].", __FUNCTION__, __LINE__, LDD_BT_RAW_LOG_DIR_PATH.c_str(), copyDir.c_str());
    }
    else
    {
        LDD_INFO_LOG("[%s(%d)] BT raw log file nothing.", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return;
}

void SnapshotLogBackupThread::backupWFRawLog(std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)]", __FUNCTION__, __LINE__);

    std::vector<std::string> logList;
    std::vector<std::string> WifilogList;
    for (std::string dir_name : wifi_dir_list)
    {
        LDD_INFO_LOG("[%s(%d)] backupWFRawLog dir path %s ", __FUNCTION__, __LINE__, (LDD_WF_RAW_LOG_DIR_PATH + "/" + dir_name).c_str());
        CommandUtil::getFileList(LDD_WF_RAW_LOG_DIR_PATH + "/" + dir_name, logList);
        for (std::string wifi_log  : logList)
        {
            std::string file_path = LDD_WF_RAW_LOG_DIR_PATH + "/" + dir_name + "/" + wifi_log;
            LDD_DEBUG_LOG("[%s(%d)]: file_path %s wifi_log %s ", __FUNCTION__, __LINE__, file_path.c_str(), wifi_log.c_str());
            if (wifi_file_list.find(wifi_log) != wifi_file_list.end())
            {
                WifilogList.push_back(LDD_WF_RAW_LOG_DIR_PATH + "/" + dir_name + "/" + wifi_log);
                LDD_DEBUG_LOG("[%s(%d)]: WifilogList %s",__FUNCTION__, __LINE__, (LDD_WF_RAW_LOG_DIR_PATH + "/" + wifi_log).c_str());
            }
        }
        logList.clear();
    }

    if (WifilogList.size() != 0)
    {
        std::string copyDir = dirPath + "/" + LDD_WF_COMMAND_LOG_DIR_NAME;
        for (std::string wifi_file : WifilogList)
        {
            LDD_DEBUG_LOG("[%s(%d)]: file_name %s >> %s", __FUNCTION__, __LINE__, wifi_file.c_str(), copyDir.c_str());
            CommandUtil::copyFile(wifi_file, copyDir);
        }
    }
}

void SnapshotLogBackupThread::backupBuildParameters(std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string filePath = dirPath + "/" + LDD_BUILD_PARAMETER_FILE_NAME;
    LDD_INFO_LOG("[%s(%d)] BuildParameters File[%s].", __FUNCTION__, __LINE__, filePath.c_str());

    std::string data = "";
    std::vector<std::pair<std::string, std::string>>::const_iterator element;
    for (element = BUILD_PARAMETER_LIST.begin(); element != BUILD_PARAMETER_LIST.end(); element++)
    {
        data += getSystemProperty(element->first, element->second);
    }

    if (data.size() > 0)
    {
        FILE* fp_w = CommandUtil::openFile(filePath, "w");

        if (fp_w != nullptr)
        {
            CommandUtil::writeFile(fp_w, data.c_str(), data.size());
            CommandUtil::closeFile(fp_w);
            LDD_INFO_LOG("[%s(%d)] Build Parameter File saved: [%s].", __FUNCTION__, __LINE__, filePath.c_str());
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] Saving Build Parameter File failed: [%s].", __FUNCTION__, __LINE__, filePath.c_str());
        }
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] Saving Build Parameter File failed: [%s].", __FUNCTION__, __LINE__, filePath.c_str());
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return;
}

std::string SnapshotLogBackupThread::getSystemProperty(std::string name, std::string prop)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string line;

    
    if (name.empty())
    {
        std::string value = android::base::GetProperty(prop, "");
        line = StringUtil::formatKeyValue(prop, value);
    }
    
    else if ((name != "IS_ENG") && (name != "IS_USERDEBUG") && (name != "IS_USER") && (name != "getSerial()"))
    {
        std::string value = android::base::GetProperty(prop, "");
        line = StringUtil::formatNameKeyValue(name, prop, value);
    }
    
    else if (name == "getSerial()")
    {
        line = StringUtil::formatNameKeyValue(name, prop, m_serialNo);
    }
    
    else
    {
        std::string type = android::base::GetProperty("ro.build.type", "");
        if (name == "IS_ENG")
        {
            line = StringUtil::formatNameKeyValue(name, prop, ((type == "eng") ? "true" : "false"));
        }
        else if (name == "IS_USERDEBUG")
        {
            line = StringUtil::formatNameKeyValue(name, prop, ((type == "userdebug") ? "true" : "false"));
        }
        else if (name == "IS_USER")
        {
            line = StringUtil::formatNameKeyValue(name, prop, ((type == "user") ? "true" : "false"));
        }
    }
    return line;
}

void SnapshotLogBackupThread::backupPstoreFile(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    CommandUtil::copyFile(LDD_PSTORE_PATH, dirPath);

    LDD_INFO_LOG("[%s] Copy File[%s -> %s].", __FUNCTION__, LDD_PSTORE_PATH.c_str(), dirPath.c_str());

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return;
}


void SnapshotLogBackupThread::backupSWVersion(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string data = "";

    if (VehicleConfigClient::getInstance().isVcdRunning())
    {
        for (auto keyInfo: SW_VERSION_KEYS)
        {
            data += getSWVersionData(keyInfo.first, keyInfo.second);
        }
    }

    data += getSlotData() + "\n";

    for (auto key: SW_PROPERTY_KEYS)
    {
        data += getSystemProperty("", key);
    }

    if (data.size() > 0)
    {
        std::string filePath = dirPath + "/" + LDD_SW_VERSION_FILE_NAME;
        FILE* fp_w = CommandUtil::openFile(filePath, "w");

        if (fp_w != nullptr)
        {
            CommandUtil::writeFile(fp_w, data.c_str(), data.size());
            CommandUtil::closeFile(fp_w);
            LDD_INFO_LOG("[%s(%d)] Save S/W Version File[%s].", __FUNCTION__, __LINE__, filePath.c_str());
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] Save S/W Version failed.", __FUNCTION__, __LINE__);
        }
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] Get S/W Version failed.", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return;
}

std::string SnapshotLogBackupThread::getSWVersionData(const std::string& key, const bool& isBCD)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string data  = "";
    std::string strVal = "";

    std::vector<uint8_t> val;
    int result = VehicleConfigClient::getInstance().getByteArray(key, val);
    if (result == ERR_SUCCESS)
    {
        if (isBCD)
        {
            strVal.reserve(sizeof(uint8_t) * val.size() * 2);
            strVal += StringUtil::convertFromBCD(val);
        }
        else
        {
            std::string stdString(val.begin(), val.end());
            strVal += stdString;
        }

        LDD_DEBUG_LOG("[%s(%d)] key=%s, val=\"%s\", size=%d", __FUNCTION__, __LINE__, key.c_str(), strVal.c_str(), static_cast<int>(strVal.size()));
    }
    else
    {
            LDD_WARN_LOG("[%s(%d)] getByteArray(%s) is failed.", __FUNCTION__, __LINE__, key.c_str());
    }

    data = StringUtil::formatKeyValue(key, strVal);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return data;
}

void SnapshotLogBackupThread::backupProcessList(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::vector<std::string> outputList;
    CommandUtil::getProcessList(outputList);

    if (outputList.size() > 0)
    {
        std::string filePath = dirPath + "/" + LDD_PROCESSLIST_FILE_NAME;
        FILE* fp_w = CommandUtil::openFile(filePath, "w");

        if (fp_w != nullptr)
        {
            LDD_INFO_LOG("[%s(%d)] Process list File[%s].", __FUNCTION__, __LINE__, filePath.c_str());
            for (unsigned long i = 0 ; i < outputList.size() ; i++)
            {
                CommandUtil::writeFile(fp_w, (void*)outputList[i].c_str(), outputList[i].length());
            }

            CommandUtil::closeFile(fp_w);
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] Save process list failed.", __FUNCTION__, __LINE__);
        }
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] Get process list failed.", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return;
}

void SnapshotLogBackupThread::backupSysDevicesSoc0Images(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string filePath = dirPath + "/" + LDD_SYS_DEVICES_SOC0_IMAGES_FILE_NAME;
    LDD_DEBUG_LOG("[%s(%d)] sys devices soc0 images[%s].", __FUNCTION__, __LINE__, filePath.c_str());

    CommandUtil::copyFile(LDD_SYS_DEVICES_SOC0_IMAGES_FILE_PATH, filePath);

    LDD_INFO_LOG("[%s] Copy File[%s -> %s].", __FUNCTION__, LDD_SYS_DEVICES_SOC0_IMAGES_FILE_PATH.c_str(), filePath.c_str());

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return;
}

std::string SnapshotLogBackupThread::getSlotData()
{
    using ::android::sp;
    using namespace ::android::hardware::boot::V1_0;
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    std::string line;
    unsigned int slot = 0;
    unsigned int numSlots = 0;
    std::string strSlotName = "";
    std::string strNumSlots = "";
    std::string data = "";
    sp<IBootControl> bootControl;
    static const std::array<std::string, 2> slotNameList = { {"A", "B"} };

    bootControl = IBootControl::getService();
    if (bootControl == nullptr)
    {
        LDD_WARN_LOG("[%s(%d)] bootControl is null", __FUNCTION__, __LINE__);
    }
    else
    {
        slot = bootControl->getCurrentSlot();
        if ((slot == 0) || (slot == 1))
        {
            strSlotName = slotNameList[slot];
        }
        else
        {
            strSlotName = std::to_string(slot);
        }

        numSlots = bootControl->getNumberSlots();
        strNumSlots = std::to_string(numSlots);
    }

    line = StringUtil::formatKeyValue("CURRENT_SLOT", strSlotName);
    LDD_DEBUG_LOG("[%s(%d)] %s", __FUNCTION__, __LINE__, line.c_str());
    data += line;

    line = StringUtil::formatKeyValue("NUMBER_OF_SLOTS", strNumSlots);
    LDD_DEBUG_LOG("[%s(%d)] %s", __FUNCTION__, __LINE__, line.c_str());
    data += line;

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return data;
}

void SnapshotLogBackupThread::backupEventLog(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    EventLogWriteThread::snapshotEventLog(dirPath);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void SnapshotLogBackupThread::backupKmsgLog(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    KmsgLogWriteThread::getInstance()->snapshotKmsgLog(dirPath);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void SnapshotLogBackupThread::backupBlkKmsgLog(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string srcFilePath = LDD_SYS_BLK_KMSG_DUMP_LOG_FILE_PATH;
    std::string dstFilePath = dirPath + "/" + LDD_SYS_BLK_KMSG_DUMP_LOG_FILE_NAME;

    struct stat s;
    int ret_stat = stat(srcFilePath.c_str(), &s);
    if (ret_stat == 0)
    {
        LDD_DEBUG_LOG("[%s] Found blk-kmsg-dump log", __FUNCTION__);
        CommandUtil::copyFile(srcFilePath, dstFilePath);
        LDD_INFO_LOG("[%s] Copy File[%s -> %s]", __FUNCTION__, srcFilePath.c_str(), dstFilePath.c_str());
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool SnapshotLogBackupThread::setSerialNo(std::string copyPath)
{
    std::string serialNo = "";
    bool ret = false;

    std::ifstream ifs(copyPath);
    if (ifs.fail())
    {
        LDD_WARN_LOG("[%s(%d)] File Open failed: [%s].", __FUNCTION__, __LINE__, copyPath.c_str());
    }
    else
    {
        getline(ifs, serialNo);
    }

    size_t readSize = serialNo.size();
    if (readSize > 0)
    {
        ret = true;
        m_serialNo = serialNo;
        LDD_INFO_LOG("[%s(%d)] SerialNo[%s].", __FUNCTION__, __LINE__, m_serialNo.c_str());
    }
    CommandUtil::deleteFile(copyPath);

    return ret;
}

} 
} 
} 
