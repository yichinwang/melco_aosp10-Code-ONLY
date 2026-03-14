/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "LogBackupManager.h"
#include "ConfigFileManager.h"
#include "SnapshotLogBackupThread.h"
#include "logdogd.h"
#include "LogdogParamFileManager.h"
#include "externalif/RequestChecker.h"
#include "GetsslogManagerThread.h"
#include "LogBackupQueueController.h"
#include "common/LogdogSerialLogWrite.h"
#include "externalif/VehicleConfigClient.h"
#include <list>
#include <cstring>

using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogBackupManager* LogBackupManager::m_instance = nullptr;


LogBackupManager* LogBackupManager::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new LogBackupManager();
    }

    return m_instance;
}

/**
 * Constructor
 */
LogBackupManager::LogBackupManager()
    : m_directoryNum(LDD_DEFAULT_DIRECTORY_NUM),
      m_screenCaptureNum(LDD_DEFAULT_SCREENCAPTURE_NUM),
      m_doubleRecPreventionTime(LDD_DEFAULT_DOUBLE_REC_PREVENT_TIME),
      m_requestTime(0),
      m_suspended(false),
      m_deviceLocation(LDD_DEFAULT_DEVICE_LOCATION),
      m_snapshotThread(nullptr),
      m_checkSanityResetThread(nullptr),
      m_checkInsertExtDevThread(nullptr),
      m_checkLogcatCrashBufferThread(nullptr)
{
}

/**
 * Destructor
 */
LogBackupManager::~LogBackupManager()
{
}

void LogBackupManager::initialize(bool isKernelPanic)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);


    CommandUtil::createDirectory(LDD_VOLATILE_MEMORY_PATH, LOGDOGD_GRP);


    CommandUtil::createDirectory(LDD_VOLATILE_MEMORY_TEMP_PATH, LOGDOGD_GRP);


    CommandUtil::createDirectory(LDD_VOLATILE_MEMORY_COLLECTINFO_PATH, LOGDOGD_GRP);


    m_directoryNum = ConfigFileManager::getInstance().getLogdogConfig()->getDirectoryNum();
    m_screenCaptureNum = ConfigFileManager::getInstance().getLogdogConfig()->getScreenCaptureNum();
    m_doubleRecPreventionTime = ConfigFileManager::getInstance().getLogdogConfig()->getDoubleRecPreventionTime();
    m_deviceLocation = ConfigFileManager::getInstance().getLogdogConfig()->getDeviceLocation();

    
    SamFunctionController::getInstance().initialize();

    
    VehicleConfigClient::getInstance().initialize();

    
    m_snapshotThread = new SnapshotLogBackupThread();
    m_snapshotThread->initialize();
    m_snapshotThread->threadStart();

    LDD_INFO_LOG("[%s(%d)] Snapshot Thread Start.", __FUNCTION__, __LINE__);

    if (!isKernelPanic)
    {
        
        m_checkSanityResetThread = new CheckSanityResetThread();
        m_checkSanityResetThread->addNotifyBackupRequestCallback(std::bind(&LogBackupManager::notifyBackupRequest, this, std::placeholders::_1, std::placeholders::_2, std::placeholders::_3, std::placeholders::_4, std::placeholders::_5) ); 
        m_checkSanityResetThread->initialize();
        m_checkSanityResetThread->threadStart();

        m_checkInsertExtDevThread = new CheckInsertExtDevThread();
        m_checkInsertExtDevThread->addNotifyBackupRequestCallback(std::bind(&LogBackupManager::notifyBackupRequest, this, std::placeholders::_1, std::placeholders::_2, std::placeholders::_3, std::placeholders::_4, std::placeholders::_5) ); 
        m_checkInsertExtDevThread->addNotifyScreencaptureRequestCallback(std::bind(&LogBackupManager::requestScreenCapture, this, std::placeholders::_1) );
        m_checkInsertExtDevThread->initialize();
        m_checkInsertExtDevThread->threadStart();

        m_checkLogcatCrashBufferThread = new CheckLogcatCrashBufferThread();
        m_checkLogcatCrashBufferThread->addNotifyBackupRequestCallback(std::bind(&LogBackupManager::notifyBackupRequest, this, std::placeholders::_1, std::placeholders::_2, std::placeholders::_3, std::placeholders::_4, std::placeholders::_5) );
        m_checkLogcatCrashBufferThread->initialize();
        m_checkLogcatCrashBufferThread->threadStart();
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupManager::terminate()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    if (m_checkInsertExtDevThread != nullptr)
    {
        m_checkInsertExtDevThread->threadAbort();
        delete m_checkInsertExtDevThread;
        m_checkInsertExtDevThread = nullptr;
    }

    if (m_checkSanityResetThread != nullptr)
    {
        m_checkSanityResetThread->threadAbort();
        delete m_checkSanityResetThread;
        m_checkSanityResetThread = nullptr;
    }

    if (m_checkLogcatCrashBufferThread != nullptr)
    {
        m_checkLogcatCrashBufferThread->threadAbort();
        delete m_checkLogcatCrashBufferThread;
        m_checkLogcatCrashBufferThread = nullptr;
    }

    terminateBackupThread();

    
    SamFunctionController::getInstance().terminate();

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void LogBackupManager::terminateBackupThread()
{
    if (m_snapshotThread != nullptr)
    {
        m_snapshotThread->threadAbort();
        delete m_snapshotThread;
        m_snapshotThread = nullptr;
    }
}



int LogBackupManager::requestLogBackup(int outputKind, int backupKind, int triggerType, int priority, std::string tagString)
{
    int result;
    std::string usbPath;
    int retQue = LDD_QUEUE_RESULT_NG;
    SerialOutputInfo serialOutput;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    serialOutput.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_TRIGGER;
    serialOutput.triggerType = triggerType;
    serialOutput.retQue = LDD_QUEUE_RESULT_OK;                          
    serialOutput.isSuccess = true;                                      
    serialOutput.tagString = tagString;
    LogdogSerialLogWrite::outputLogBackup(serialOutput);

    
    struct SnapshotLogBackupInfo reqLogBackupInfo;
    reqLogBackupInfo.outputKind = outputKind;
    reqLogBackupInfo.backupKind = backupKind;
    reqLogBackupInfo.triggerType = triggerType;
    reqLogBackupInfo.priority = priority;
    if (std::string(tagString) == LDD_TAG_STRING_COPY)
    {
        reqLogBackupInfo.moveType = LDD_MOVE_TYPE_COPY;
        reqLogBackupInfo.tagString = "";
    }
    else
    {
        reqLogBackupInfo.tagString = tagString;
    }

    LDD_INFO_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s]",
        __FUNCTION__, __LINE__,
        reqLogBackupInfo.outputKind,
        reqLogBackupInfo.backupKind,
        reqLogBackupInfo.triggerType,
        reqLogBackupInfo.priority,
        reqLogBackupInfo.tagString.c_str());

    
    
    if ((triggerType == LDD_TRIGGER_TYPE_DIAG) &&
        ((outputKind == LDD_OUTPUT_KIND_USB_MEMORY) || (outputKind == LDD_OUTPUT_KIND_SD_CARD)))
    {
        LDD_INFO_LOG("[%s(%d)] Backup request change backup kind(%d->%d).", __FUNCTION__, __LINE__, reqLogBackupInfo.backupKind, LDD_EXT_KIND_SNAPSHOTANDLOGGET);
        reqLogBackupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
        reqLogBackupInfo.extDevPath = getSpecialFilePath(outputKind);
        LDD_INFO_LOG("[%s(%d)] Set USB path[%s]", __FUNCTION__, __LINE__, reqLogBackupInfo.extDevPath.c_str());
    }
    

    std::lock_guard<std::mutex> lock(lb_mtx);

    
    result = checkLogBackupReq(&reqLogBackupInfo);

    if (result == LDD_MSG_RESULT_SUCCESS)
    {
        
        retQue = LogBackupQueueController::getInstance().addQueue(reqLogBackupInfo, &result);

        if (retQue == LDD_QUEUE_RESULT_OK)
        {
            
            
            LDD_INFO_LOG("[%s(%d)] Snapshot Backup prepare", __FUNCTION__, __LINE__);

            
            VolatileMemoryManager::getInstance()->backupPrepareNotify();
        }
        else if (retQue == LDD_QUEUE_RESULT_QUEUING)
        {
            LDD_INFO_LOG("[%s(%d)] Snapshot Backup queuing", __FUNCTION__, __LINE__);
        }
        else if (retQue == LDD_QUEUE_RESULT_CANCEL)
        {
            LDD_INFO_LOG("[%s(%d)] Snapshot Backup cancel", __FUNCTION__, __LINE__);
            

            if (!m_snapshotThread->isRunning())
            {
                
                LDD_WARN_LOG("[%s(%d)] Snapshot Thread is not running.", __FUNCTION__, __LINE__);

                
                struct SnapshotLogBackupInfo snapshotLogBackupInfo = LogBackupQueueController::getInstance().getQueue();

                
                serialOutput.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_DELETE;
                serialOutput.triggerType = snapshotLogBackupInfo.triggerType;
                serialOutput.retQue = LDD_QUEUE_RESULT_OK;                          
                serialOutput.isSuccess = true;                                      
                serialOutput.tagString = snapshotLogBackupInfo.tagString;
                LogdogSerialLogWrite::outputLogBackup(serialOutput);

                
                LogBackupQueueController::getInstance().deleteExecQueue();

                LDD_INFO_LOG("[%s(%d)] Delete queue before execution.", __FUNCTION__, __LINE__);
            }
            else
            {
                
                LDD_INFO_LOG("[%s(%d)] Execution of abort processing as it is running.", __FUNCTION__, __LINE__);

                
                m_snapshotThread->backupCancel();
            }
        }
        else
        {
            LDD_INFO_LOG("[%s(%d)] Snapshot Backup queuing over", __FUNCTION__, __LINE__);
        }
    }
    else
    {
        
        LDD_WARN_LOG("[%s(%d)] Backup request check error(%d).", __FUNCTION__, __LINE__, result);
    }

    
    serialOutput.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_ADD;
    serialOutput.triggerType = reqLogBackupInfo.triggerType;
    serialOutput.retQue = retQue;
    serialOutput.isSuccess = true;                                      
    serialOutput.tagString = reqLogBackupInfo.tagString;
    LogdogSerialLogWrite::outputLogBackup(serialOutput);

    if (result != LDD_MSG_RESULT_SUCCESS)
    {
        
        notifyBackupStart(false, result, reqLogBackupInfo.outputKind, reqLogBackupInfo.backupKind, reqLogBackupInfo.triggerType, reqLogBackupInfo.tagString);
    }

    LDD_DEBUG_LOG("[%s(%d)] end[%d].", __FUNCTION__, __LINE__, result);

    return result;
}


int LogBackupManager::checkLogBackupReq(struct SnapshotLogBackupInfo* reqLogBackupInfo)
{
    int result = LDD_MSG_RESULT_SUCCESS;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_INFO_LOG("[%s(%d)] Suspended:%d.", __FUNCTION__, __LINE__, m_suspended);

    
    if ((reqLogBackupInfo->triggerType == LDD_TRIGGER_TYPE_EXTDEV) ||
        (reqLogBackupInfo->triggerType == LDD_TRIGGER_TYPE_DIAG) ||
        (reqLogBackupInfo->triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND))
    {
        
        if (m_suspended == true)
        {
            LDD_WARN_LOG("[%s(%d)] During Suspended!", __FUNCTION__, __LINE__);
            return LDD_MSG_RESULT_ERR_DURING_SUSPENDED;
        }

        
        if (!VehicleConfigClient::getInstance().isAllLogCollection() &&
            !SamFunctionController::getInstance().isSamFunction() &&
            !ShipmentLog::isShipmentRequest(reqLogBackupInfo))
        {
            LDD_INFO_LOG("[%s(%d)] VC all log collection invalid & SAM invalid & trigger Snapshot from external device invalid", __FUNCTION__, __LINE__);
            return LDD_MSG_RESULT_ERR_OTHER_REASON;
        }
    }

    
    if (reqLogBackupInfo->triggerType == LDD_TRIGGER_TYPE_EXTDEV)
    {
        std::string extDevPath = m_checkInsertExtDevThread->getDetectExtDevPath(reqLogBackupInfo->outputKind);
        if (extDevPath.empty())
        {
            LDD_ERROR_LOG("[%s(%d)] Request external device path empty!", __FUNCTION__, __LINE__);
            return LDD_MSG_RESULT_ERR_NOT_INSERTED;
        }
        else
        {
            reqLogBackupInfo->extDevPath = extDevPath;
            LDD_INFO_LOG("[%s(%d)] Set external device path[%s]", __FUNCTION__, __LINE__, reqLogBackupInfo->extDevPath.c_str());
        }
    }
    else
    {
        if ((reqLogBackupInfo->outputKind == LDD_OUTPUT_KIND_USB_MEMORY) || (reqLogBackupInfo->outputKind == LDD_OUTPUT_KIND_SD_CARD))
        {
            if (getSpecialFilePath(reqLogBackupInfo->outputKind).empty())
            {
                LDD_INFO_LOG("[%s(%d)] Not found Special file directory.!", __FUNCTION__, __LINE__);
                return LDD_MSG_RESULT_ERR_NOT_INSERTED;
            }
        }
    }

    if ((reqLogBackupInfo->outputKind == LDD_OUTPUT_KIND_EXTERNALLOGGER) &&
        (!ExLoggerTransmissionManager::getInstance()->isExLoggerEnabled()))
    {
        LDD_WARN_LOG("[%s] External Logger not enabled", __FUNCTION__);
        return LDD_MSG_RESULT_ERR_EXTERNALLOGGER_DISABLED;
    }

    if (!ConfigFileManager::getInstance().getLogdogConfig()->getSnapshotBackupEnabled())
    {
        if (reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOT)
        {
            LDD_WARN_LOG("[%s] SnapshotLog trigger not enabled(ALL)", __FUNCTION__);
            return LDD_MSG_RESULT_ERR_OTHER_REASON;
        }
        else if (reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET)
        {
            
            LDD_WARN_LOG("[%s] Change outputKind[%d->%d], backupkind[%d->%d]", __FUNCTION__,
                            reqLogBackupInfo->outputKind, LDD_OUTPUT_KIND_USB_MEMORY,
                            reqLogBackupInfo->backupKind, LDD_EXT_KIND_LOGGET);
            reqLogBackupInfo->outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
            reqLogBackupInfo->backupKind = LDD_EXT_KIND_LOGGET;
        }
    }

    if ((m_directoryNum == 0) &&
        (reqLogBackupInfo->outputKind == LDD_OUTPUT_KIND_UFS) &&
        (reqLogBackupInfo->triggerType != LDD_TRIGGER_TYPE_GETSSLOG_COMMAND))
    {
        if (reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOT)
        {
            LDD_WARN_LOG("[%s] SnapshotLog directory num zero.", __FUNCTION__);
            return LDD_MSG_RESULT_ERR_OTHER_REASON;
        }
        else if (reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET)
        {
            
            LDD_WARN_LOG("[%s] Change backup kind[%d -> %d]", __FUNCTION__, reqLogBackupInfo->backupKind, LDD_EXT_KIND_LOGGET);
            reqLogBackupInfo->backupKind = LDD_EXT_KIND_LOGGET;
        }
    }

    
    if (reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOT)
    {
        
        long reqTime = CommandUtil::getCurrentTickLong();

        
        if (reqTime < m_requestTime + m_doubleRecPreventionTime /* CONFIG_INTERVAL */)
        {
            LDD_WARN_LOG("[%s(%d)] end(Interval check error).", __FUNCTION__, __LINE__);
            result = LDD_MSG_RESULT_ERR_BUSY;
        }
        else
        {
            
            m_requestTime = reqTime;
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, result);

    return result;
}

std::string LogBackupManager::getSpecialFilePath(int outputKind)
{
    std::string extDevPath;

    std::vector<std::string> storageList;
    CommandUtil::getFileList(LDD_STORAGE_PATH, storageList);

    LogdogConfig* logdogConfig = ConfigFileManager::getInstance().getLogdogConfig();
    std::string externalMemoryBackupSpecialFileLogdog = logdogConfig->getExternalMemoryBackupSpecialFileLogdog();
    std::string externalMemoryBackupSpecialFileDiag = logdogConfig->getExternalMemoryBackupSpecialFileDiag();

    int storageNum = static_cast<int>(storageList.size());
    for ( int index = 0 ; index < storageNum ; index++)
    {
        if (outputKind != LDD_OUTPUT_KIND_STANDARD
            && outputKind != LDD_OUTPUT_KIND_USB_MEMORY
#ifdef LDD_TYPES_STORAGE_ON
            && outputKind != LDD_OUTPUT_KIND_SD_CARD
#endif
            )
        {
            break;
        }
#ifndef LDD_TYPES_STORAGE_ON
        if (storageList[index] == "emulated" ||
            storageList[index] == "self")
#else
        if ((outputKind == LDD_OUTPUT_KIND_USB_MEMORY && storageList[index].find("usb") != 0) ||
            (outputKind == LDD_OUTPUT_KIND_SD_CARD && storageList[index].find("sd") != 0) ||
            (outputKind == LDD_OUTPUT_KIND_STANDARD && storageList[index].find("usb") != 0 && storageList[index].find("sd") != 0))
#endif
        {
            continue;
        }
        
        std::string directoryPath = LDD_STORAGE_PATH + "/" + storageList[index];
        struct stat s_dir;
        int ret_stat_dir = stat(directoryPath.c_str(), &s_dir);
        if ((ret_stat_dir == 0) && (S_ISDIR(s_dir.st_mode)))
        {
            LDD_DEBUG_LOG("[%s(%d)] Directory check[%s].", __FUNCTION__, __LINE__, directoryPath.c_str());

            
            std::string logdogSpecialFile = directoryPath + "/" + externalMemoryBackupSpecialFileLogdog;
            struct stat s_logdog;
            int ret_stat_logodg = stat(logdogSpecialFile.c_str(), &s_logdog);
            if (ret_stat_logodg == 0)
            {
                
                if (S_ISREG(s_logdog.st_mode) && s_logdog.st_size == 0)
                {
                    extDevPath = directoryPath;
                    LDD_INFO_LOG("[%s(%d)] Found Special file directory[%s].", __FUNCTION__, __LINE__, extDevPath.c_str());
                    break;
                }
            }

            
            
            std::string diagSpecialFile = directoryPath + "/" + externalMemoryBackupSpecialFileDiag;
            struct stat s_diag;
            int ret_stat_diag = stat(diagSpecialFile.c_str(), &s_diag);
            if (ret_stat_diag == 0)
            {
                
                if (S_ISREG(s_diag.st_mode) && s_diag.st_size == 0)
                {
                    extDevPath = directoryPath;
                    LDD_INFO_LOG("[%s(%d)] Found DIAG Special file directory[%s].", __FUNCTION__, __LINE__, extDevPath.c_str());
                    break;
                }
            }
            
        }
    }

    return extDevPath;
}


void LogBackupManager::notifySnapshotLogBackup()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    struct SnapshotLogBackupInfo snapshotLogBackupInfo = LogBackupQueueController::getInstance().getQueue();
    LDD_INFO_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s, extDevPath:%s]",
        __FUNCTION__, __LINE__,
        snapshotLogBackupInfo.outputKind,
        snapshotLogBackupInfo.backupKind,
        snapshotLogBackupInfo.triggerType,
        snapshotLogBackupInfo.priority,
        snapshotLogBackupInfo.tagString.c_str(),
        snapshotLogBackupInfo.extDevPath.c_str());

    if (snapshotLogBackupInfo.backupKind != LDD_EXT_KIND_NONE)
    {
        
        if (!m_snapshotThread->isRunning())
        {
            LDD_INFO_LOG("[%s(%d)] Backup thread execute.", __FUNCTION__, __LINE__);

            
            m_snapshotThread->setLogBackupInfo(snapshotLogBackupInfo);

            
            m_snapshotThread->notifyBackupExecute();
        }
        else
        {
            
            LDD_WARN_LOG("[%s(%d)] Snapshot Log Skip.", __FUNCTION__, __LINE__);

            if (snapshotLogBackupInfo.triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND)
            {
                
                GetsslogManagerThread::getInstance().setResultToCommand(LDD_GETSSLOG_EXECUTE_ERROR);
            }

            
            notifyBackupStart(false,
                              LDD_MSG_RESULT_ERR_OTHER_REASON,
                              snapshotLogBackupInfo.outputKind,
                              snapshotLogBackupInfo.backupKind,
                              snapshotLogBackupInfo.triggerType,
                              snapshotLogBackupInfo.tagString);

            
            notifySnapshotLogBackupFin();
        }
    }
    else
    {
        
        LDD_WARN_LOG("[%s(%d)] No data in queue!!", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}


void LogBackupManager::notifySnapshotLogBackupFin()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    std::lock_guard<std::mutex> lock(lb_mtx);

    
    struct SnapshotLogBackupInfo snapshotLogBackupInfo = LogBackupQueueController::getInstance().getQueue();

    if (snapshotLogBackupInfo.backupKind != LDD_EXT_KIND_NONE)
    {
        
        
        if (snapshotLogBackupInfo.triggerType == LDD_TRIGGER_TYPE_RESET_KPANIC)
        {
            
            LogBackupQueueController::getInstance().clearQueue();

            
            if (m_setPropertyPstoreClearRequestCallback)
            {
                m_setPropertyPstoreClearRequestCallback();

                
                m_setPropertyPstoreClearRequestCallback = nullptr;
            }
            
            if (m_setSnapshotLogBackupDoneCallback)
            {
                m_setSnapshotLogBackupDoneCallback();

                
                m_setSnapshotLogBackupDoneCallback = nullptr;
            }
        }
        else
        {
            
            LogBackupQueueController::getInstance().deleteExecQueue();

            
            if (LogBackupQueueController::getInstance().isQueue())
            {
                LDD_INFO_LOG("[%s(%d)] Queuing Data Resume.", __FUNCTION__, __LINE__);

                
                VolatileMemoryManager::getInstance()->backupPrepareNotify();
            }
        }
    }
    else
    {
        
        LDD_WARN_LOG("[%s(%d)] No data in queue!!", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupManager::backupUSB(struct SnapshotLogBackupInfo snapshotLogBackupInfo)
{
    bool result = true;
    int extInfo = LDD_MSG_RESULT_SUCCESS;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_INFO_LOG("[%s(%d)] USB Backup Execute.", __FUNCTION__, __LINE__);

    if (!isBackupCancel())
    {
        
        struct stat s;
        int ret_stat = stat(snapshotLogBackupInfo.extDevPath.c_str(), &s);
        if (ret_stat == 0)
        {

            result = SamFunctionController::getInstance().extMemLogBackupExecute(LDD_PERSISTENT_STORAGE_PATH, snapshotLogBackupInfo.extDevPath, snapshotLogBackupInfo.moveType == LDD_MOVE_TYPE_COPY);

            if (result == false)
            {
                LDD_WARN_LOG("[%s(%d)] Backup to external memory failed!", __FUNCTION__, __LINE__);
                extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
            }
        }
        else
        {
            LDD_ERROR_LOG("[%s(%d)] No external memory!", __FUNCTION__, __LINE__);
            result = false;
            extInfo = LDD_MSG_RESULT_ERR_NOT_INSERTED;
        }
    }
    else
    {
        
        LDD_ERROR_LOG("[%s(%d)] Backup cancel!", __FUNCTION__, __LINE__);
        result = false;
        extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
    }

    
    int outputKind = snapshotLogBackupInfo.outputKind;
    if ((outputKind != LDD_OUTPUT_KIND_USB_MEMORY) && (outputKind != LDD_OUTPUT_KIND_SD_CARD))
    {
        outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
    }

    
    notifyBackupResult(result,
                       extInfo,
                       outputKind,
                       snapshotLogBackupInfo.backupKind,
                       snapshotLogBackupInfo.triggerType,
                       "",
                       snapshotLogBackupInfo.tagString);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupManager::generationManagement(std::string dirPath, int generationNumMax, std::string currentSerialNumber)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] dirPath[%s].", __FUNCTION__, __LINE__, dirPath.c_str());
    LDD_DEBUG_LOG("[%s(%d)] Generation MAX[%d].", __FUNCTION__, __LINE__, generationNumMax);
    LDD_DEBUG_LOG("[%s(%d)] Current Serial Number[%s].", __FUNCTION__, __LINE__, currentSerialNumber.c_str());

    
    std::vector<std::string> generationList;
    CommandUtil::getFileList(dirPath, generationList);

    int generationListNum = static_cast<int>(generationList.size());
    LDD_DEBUG_LOG("[%s(%d)] Generation Management Num:%d.", __FUNCTION__, __LINE__, generationListNum);

    
    
    int deleteNum = generationListNum - generationNumMax + 1;
    LDD_DEBUG_LOG("[%s(%d)] Generation delete num:%d", __FUNCTION__, __LINE__, deleteNum);

    if ((generationNumMax > 0) && (deleteNum > 0))
    {
        
        int dirNameLen = static_cast<int>(std::strlen(generationList[0].c_str()));
        int offset;
        for ( offset = 0 ; offset < dirNameLen ; offset++)
        {
            LDD_DEBUG_LOG("[%s(%d)] dirNameLen char:%c.", __FUNCTION__, __LINE__, generationList[0][offset]);
            if (std::isdigit(generationList[0][offset]) != 0)
            {
                LDD_DEBUG_LOG("[%s(%d)] Number offset:%d.", __FUNCTION__, __LINE__, offset);
                break;
            }
        }

        
        if (offset == dirNameLen)
        {
            offset = 0;
        }

        int index;
        for ( index = 0 ; index < generationListNum ; index++)
        {
            LDD_DEBUG_LOG("[%s(%d)] Directory[%d]:%s", __FUNCTION__, __LINE__, index, generationList[index].c_str());

            if (generationList[index].compare(offset, 4, currentSerialNumber) >= 0)
            {
                LDD_DEBUG_LOG("[%s(%d)] Generation find[%d]:%s", __FUNCTION__, __LINE__, index, generationList[index].c_str());
                break;
            }
        }

        if (index == generationListNum)
        {
            
            index = 0;
            LDD_DEBUG_LOG("[%s(%d)] Generation list end[%d]", __FUNCTION__, __LINE__, index);
        }
        else
        {
            
            int fileNum = generationListNum - index;
            LDD_DEBUG_LOG("[%s(%d)] Generation end file num[%d]", __FUNCTION__, __LINE__, fileNum);

            if (fileNum < deleteNum)
            {
                
                for (int i = index ; i < generationListNum ; i++)
                {
                    
                    std::string oldDirPath = dirPath + "/" + generationList[i];

                    
                    CommandUtil::deleteFile(oldDirPath);

                    LDD_INFO_LOG("[%s(%d)] Delete Dir:%s.", __FUNCTION__, __LINE__, oldDirPath.c_str());
                }

                
                deleteNum -= fileNum;
                LDD_DEBUG_LOG("[%s(%d)] Update generation delete num:%d", __FUNCTION__, __LINE__, deleteNum);

                
                index = 0;
            }
        }

        
        for (int i = index ; i < index + deleteNum ; i++)
        {
            
            std::string oldDirPath = dirPath + "/" + generationList[i];

            
            CommandUtil::deleteFile(oldDirPath);

            LDD_INFO_LOG("[%s(%d)] Delete Dir:%s.", __FUNCTION__, __LINE__, oldDirPath.c_str());
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool LogBackupManager::isSnapshotBackup()
{
    return (LogBackupQueueController::getInstance().isQueue());
}

bool LogBackupManager::isLogSavingState()
{
    bool ret = false;

    if (m_suspended == false)
    {
        std::lock_guard<std::mutex> lock(lb_mtx);

        LDD_INFO_LOG("[%s(%d)] isLogSavingState() first called!", __FUNCTION__, __LINE__);
        m_suspended = true;
    }

    if (LogBackupQueueController::getInstance().isQueue() || m_snapshotThread->isRunning())
    {
        LDD_INFO_LOG("[%s(%d)] Saving log data. SnapshotLog[SnapshotLog[QueEmpty:%d, isRunning:%d]",
                        __FUNCTION__, __LINE__,
                        LogBackupQueueController::getInstance().isQueue(),
                        m_snapshotThread->isRunning());
        ret = true;
    }
    else
    {
        LDD_INFO_LOG("[%s(%d)] Not saving (saving process is finished)", __FUNCTION__, __LINE__);
    }

    return ret;
}

bool LogBackupManager::isBackupCancel()
{
    bool ret = false;
    if(m_snapshotThread)
    {
        ret = m_snapshotThread->isBackupCancel();
    }
    return ret;
}

int LogBackupManager::collectLogKind()
{
    int collectLogKind = LDD_COLLECT_LOG_SYSTEM;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    if (VehicleConfigClient::getInstance().isAllLogCollection())
    {
        
        collectLogKind = LDD_COLLECT_LOG_ALL;
        LDD_INFO_LOG("[%s(%d)] Collect all logs.(VC all log collect valid)", __FUNCTION__, __LINE__);
    }
    else
    {
        
        collectLogKind = SamFunctionController::getInstance().judgeIncludeAllLog();
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return collectLogKind;
}

void LogBackupManager::notifyBackupFunctionSuspend()
{
    std::lock_guard<std::mutex> lock(lb_mtx);

    m_suspended = true;
    LDD_INFO_LOG("[%s(%d)] Change suspended flag enable.", __FUNCTION__, __LINE__);
}

void LogBackupManager::notifyBackupFunctionResume()
{
    std::lock_guard<std::mutex> lock(lb_mtx);

    m_suspended = false;
    LDD_INFO_LOG("[%s(%d)] Change suspended flag disable.", __FUNCTION__, __LINE__);
}


int LogBackupManager::checkScreenCaptureReq(int outputKind)
{
    int result = LDD_MSG_RESULT_SUCCESS;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(lb_mtx);

    
    if (m_suspended == true)
    {
        LDD_WARN_LOG("[%s(%d)] During Suspended!", __FUNCTION__, __LINE__);
        return LDD_MSG_RESULT_ERR_DURING_SUSPENDED;
    }

    
    if ((!VehicleConfigClient::getInstance().isAllLogCollection()) &&
        (!SamFunctionController::getInstance().isSamFunction()))
    {
        LDD_INFO_LOG("[%s(%d)] VC all log collection invalid & SAM invalid", __FUNCTION__, __LINE__);
        return LDD_MSG_RESULT_ERR_OTHER_REASON;
    }

    
    if ((outputKind == LDD_OUTPUT_KIND_USB_MEMORY) || (outputKind == LDD_OUTPUT_KIND_SD_CARD))
    {
        if (getSpecialFilePath(outputKind).empty())
        {
            LDD_INFO_LOG("[%s(%d)] Not found Special file directory.!", __FUNCTION__, __LINE__);
            result = LDD_MSG_RESULT_ERR_NOT_INSERTED;
        }
    }

    if ((outputKind == LDD_OUTPUT_KIND_EXTERNALLOGGER) &&
        (!ExLoggerTransmissionManager::getInstance()->isExLoggerEnabled()))
    {
        LDD_WARN_LOG("[%s] External Logger not enabled", __FUNCTION__);
        return LDD_MSG_RESULT_ERR_EXTERNALLOGGER_DISABLED;
    }

    if ((m_screenCaptureNum == 0) && (outputKind == LDD_OUTPUT_KIND_UFS))
    {
        LDD_WARN_LOG("[%s] ScreenCapture directory num zero.", __FUNCTION__);
        return LDD_MSG_RESULT_ERR_OTHER_REASON;
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return result;
}

bool LogBackupManager::saveScreenCapture(TransferFileInfo& info, std::string imageDirName)
{
    bool ret = false;
    std::string imagePath;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_INFO_LOG("[%s(%d)] Output Kind:%d", __FUNCTION__, __LINE__, info.outputKind);

    
    if (imageDirName.empty())
    {
        LDD_DEBUG_LOG("[%s(%d)] Screen Capture path empty.", __FUNCTION__, __LINE__);

        ret = false;
    }
    else
    {
        
        imagePath = LDD_VOLATILE_MEMORY_COLLECTINFO_PATH + "/" + imageDirName;

        
        std::string serialNumber = getParamNumber(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);

        
        
        std::vector<std::string> captureList;
        CommandUtil::getFileList(imagePath, captureList);

        LDD_DEBUG_LOG("[%s(%d)] ScreenCaptureList Directory Num:%d.", __FUNCTION__, __LINE__, static_cast<int>(captureList.size()));

        
        std::vector<std::string> file_param = StringUtil::split(captureList[0], '.');
        std::vector<std::string> cut_param = StringUtil::split(file_param[0], '_');

        
        std::string timeString = cut_param[1] + "_" + cut_param[2];

        
        std::string tmpFileName = m_deviceLocation + serialNumber + "_" + timeString + "_" + LDD_TAG_STRING_CAPTURE;

        std::string tmpDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName + "/" + tmpFileName;
        CommandUtil::createDirectory(tmpDirPath, LOGDOGD_GRP);

        
        for (unsigned long i = 0 ; i < captureList.size() ; i++)
        {
            std::string copyPath = imagePath + "/" + captureList[i];
            CommandUtil::copyFile(copyPath, tmpDirPath);

            LDD_INFO_LOG("[%s(%d)] ScreenCapture File[%s -> %s].", __FUNCTION__, __LINE__, copyPath.c_str(), tmpDirPath.c_str());
        }

        
        LDD_DEBUG_LOG("[%s(%d)] Delete Screen Capture temp Directory.[%s]", __FUNCTION__, __LINE__, imagePath.c_str());
        CommandUtil::deleteFile(imagePath);
        imagePath.clear();

        LDD_INFO_LOG("[%s(%d)] ScreenCapture Compress[%s].", __FUNCTION__, __LINE__, tmpDirPath.c_str());
        CommandUtil::compressDirectory(LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName, tmpFileName);

        
        CommandUtil::deleteFile(tmpDirPath);

        
        std::vector<std::string> tmpMoveFilePath = createMoveFileList(tmpFileName);

        
        info.fileName = tmpFileName; 
        info.filefullPath = tmpMoveFilePath; 
        info.generationNum = m_screenCaptureNum;
        info.serialNumber = serialNumber;
        info.sendType = LDD_SEND_DATA_TYPE_FILE;

        
        ret = LogBackupFileTransferManager::getInstance()->logFileTransfer(&info);

        if (!ret)
        {
            
            info.fileName = "";
        }
        else
        {
            
            execSnapshotLogSync(info.outputKind);
        }

        
        CommandUtil::deleteFile(LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

std::vector<std::string> LogBackupManager::createMoveFileList(std::string tmpFileName)
{
    std::vector<std::string> tmpMoveFilePath;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    std::string tmpFilePath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName + "/" + tmpFileName + "." + LDD_UTILS_COMPRESS_EXTENSION;

#ifdef LDD_ENC_ON
    
    std::string tmpMoveDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName;

    
    std::string output_filename = tmpMoveDirPath + "/" + tmpFileName + LDD_ENCRYPT_EXTENSION;
    std::string enckey_filename = tmpMoveDirPath + "/" + tmpFileName + LDD_ENCRYPT_KEY_EXTENSION;

    LDD_DEBUG_LOG("[%s] tmpFilePath[%s].", __FUNCTION__, tmpFilePath.c_str());
    LDD_DEBUG_LOG("[%s] output_filename[%s].", __FUNCTION__, output_filename.c_str());
    LDD_DEBUG_LOG("[%s] enckey_filename[%s].", __FUNCTION__, enckey_filename.c_str());

    
    com::mitsubishielectric::ahu::logenc::EncryptError ret_enc =
        com::mitsubishielectric::ahu::logenc::LogEncryption().encryptLogFile(tmpFilePath, output_filename, enckey_filename);

    
    CommandUtil::deleteFile(tmpFilePath);
    LDD_DEBUG_LOG("[%s(%d)] Delete compressed file[%s].", __FUNCTION__, __LINE__, tmpFilePath.c_str());

    if (ret_enc != com::mitsubishielectric::ahu::logenc::EncryptError::OK)
    {
        LDD_ERROR_LOG("[%s(%d)] Encryption failure.", __FUNCTION__, __LINE__);

        
        CommandUtil::deleteFile(tmpMoveDirPath);
    }
    else
    {
        LDD_INFO_LOG("[%s(%d)] Encryption successful[%s].", __FUNCTION__, __LINE__, tmpMoveDirPath.c_str());

        
        tmpMoveFilePath.push_back(output_filename);
        tmpMoveFilePath.push_back(enckey_filename);
    }
#else   
    
    tmpMoveFilePath.push_back(tmpFilePath);
#endif  

    int tmpMoveFileNum = static_cast<int>(tmpMoveFilePath.size());
    LDD_INFO_LOG("[%s(%d)] Move List num:%d", __FUNCTION__, __LINE__, tmpMoveFileNum);
    for (int i = 0 ; i < tmpMoveFileNum ; i++)
    {
        LDD_INFO_LOG("[%s(%d)] Move List[%d]:%s", __FUNCTION__, __LINE__, i, tmpMoveFilePath[i].c_str());
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return tmpMoveFilePath;
}

void LogBackupManager::execSnapshotLogSync(int outputKind)
{



    if (outputKind == LDD_OUTPUT_KIND_UFS)
    {
        
        LDD_INFO_LOG("[%s(%d)] Logdog Sync Start !", __FUNCTION__, __LINE__);
        sync();
        LDD_INFO_LOG("[%s(%d)] Logdog Sync End !", __FUNCTION__, __LINE__);
    }
}

std::string LogBackupManager::getParamNumber(std::string paramKey)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(paramNum_mtx);

    
    std::string paramNumber_str = LogdogParamFileManager::getInstance().getParamFileValue(paramKey);

    if (paramNumber_str == LDD_PARAM_FILE_DEFAULT_PARAM)
    {
        LDD_INFO_LOG("[%s(%d)] Set param number default.", __FUNCTION__, __LINE__);
        paramNumber_str = LDD_DEFAULT_PARAM_NUMBER;
    }

    
    int paramNumber;

    
    int retConvert = StringUtil::convertValueFromString(paramNumber_str, &paramNumber, 10);
    if (retConvert == 0)
    {
        
        paramNumber += 1;

        
        if (paramNumber > LDD_MAX_PARAM_NUMBER)
        {
            paramNumber = LDD_MIN_PARAM_NUMBER;
            LDD_INFO_LOG("[%s(%d)] Param number MAX over(%d).", __FUNCTION__, __LINE__, paramNumber);
        }
    }
    else
    {
        
        paramNumber = LDD_MIN_PARAM_NUMBER;
        LDD_WARN_LOG("[%s(%d)] Param number conversion failure(%d).", __FUNCTION__, __LINE__, paramNumber);
    }

    char updateNumber[LDD_PARAM_NUMBER_LEN] = {0};
    snprintf(updateNumber, LDD_PARAM_NUMBER_LEN, "%04d", paramNumber);
    bool result = LogdogParamFileManager::getInstance().setParamFileValue(paramKey, updateNumber, true);

    if (result == false)
    {
        LDD_WARN_LOG("[%s(%d)] Parameter file update failed.", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%s).", __FUNCTION__, __LINE__, paramNumber_str.c_str());

    return paramNumber_str;
}


std::string LogBackupManager::getSerialNumberParamValue()
{
    
    return LogdogParamFileManager::getInstance().getParamFileValue(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY);
}

void LogBackupManager::notifyBackupRequest(int outputKind, int bkReqKind, int triggerType, int priority, std::string tagString)
{
    
    requestLogBackup(outputKind, bkReqKind, triggerType, priority, tagString);
}

bool LogBackupManager::judgeIfShowPopup(std::string const & tagString)
{
    std::list<std::string> disabledTags {
        "SYS_CRASH"
    };
    bool isShowPopup = true;
    for (auto& tag : disabledTags)
    {
        if (tagString.find(tag) != std::string::npos)
        {
            isShowPopup = false;
            break;
        }
    }
    return isShowPopup;
}

void LogBackupManager::notifyBackupStart(bool isStarted, int enabledExtraInfo, int outputKind, int backupKind, int triggerType, std::string tagString)
{
    struct SnapshotLogBackupInfo reqLogBackupInfo = { outputKind, backupKind, triggerType };

    if ((isStarted == false) && (triggerType != LDD_TRIGGER_TYPE_DIAG))
    
    {
        if ((enabledExtraInfo == LDD_MSG_RESULT_ERR_BUSY) ||
            ((triggerType != LDD_TRIGGER_TYPE_EXTDEV) &&
             (triggerType != LDD_TRIGGER_TYPE_DIAG) &&
             (triggerType != LDD_TRIGGER_TYPE_GETSSLOG_COMMAND)))
        {
            LDD_INFO_LOG("[%s(%d)] Notify Backup Start SKIP!!(TriggerType:%d, enabledExtraInfo:%d)", __FUNCTION__, __LINE__, triggerType, enabledExtraInfo);
            return;
        }
    }

    
    SerialOutputInfo serialOutput;
    serialOutput.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_START;
    serialOutput.triggerType = triggerType;
    serialOutput.isSuccess = isStarted;
    serialOutput.tagString = tagString;
    LogdogSerialLogWrite::outputLogBackup(serialOutput);

    
    changeNotificationTrigger(&triggerType);

    
    
    if (triggerType != LDD_TRIGGER_TYPE_DIAG)
    {
        LDD_INFO_LOG("[%s(%d)] Notify Backup Start change trigger type(%d->%d).", __FUNCTION__, __LINE__, triggerType, LDD_TRIGGER_TYPE_EXTDEV);
        triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    }

    
    if (backupKind == LDD_EXT_KIND_BUGREPORT)
    {
        LDD_INFO_LOG("[%s(%d)] Notify Backup Start change backup kind(%d->%d).", __FUNCTION__, __LINE__, backupKind, LDD_EXT_KIND_SNAPSHOT);
        backupKind = LDD_EXT_KIND_SNAPSHOT;
    }
    

    
    bool isShowPopup = false;
    if (VehicleConfigClient::getInstance().isAllLogCollection() ||
        SamFunctionController::getInstance().isSamFunction() ||
        ShipmentLog::isShipmentRequest(&reqLogBackupInfo))
    {
        isShowPopup = true;
    }

#ifdef LDD_POPUP_DISABLE_ON
    isShowPopup = isShowPopup && judgeIfShowPopup(tagString);
#endif

    LDD_INFO_LOG("[%s(%d)] Notify Backup Start.[result:%d, result_ext:%d, outputKind:%d, backupKind:%d, triggerType:%d, showPopup:%d]",
            __FUNCTION__, __LINE__,
            isStarted,
            enabledExtraInfo,
            outputKind,
            backupKind,
            triggerType,
            isShowPopup);

    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_BACKUP_START;
    ev.isStarted = isStarted;
    ev.enabledExtraInfo = enabledExtraInfo;
    ev.outputKind = outputKind;
    ev.kindExtraInfo = backupKind;
    ev.triggerKind = triggerType;
    ev.isShowPopup = isShowPopup;

    
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
}

void LogBackupManager::notifyBackupResult(bool isSuccess, int enabledExtraInfo, int outputKind, int backupKind, int triggerType, std::string directoryName, std::string tagString)
{
    notifyBackupResult(isSuccess, enabledExtraInfo, outputKind, backupKind, triggerType, directoryName, tagString, false);
}

void LogBackupManager::notifyBackupResult(bool isSuccess, int enabledExtraInfo, int outputKind, int backupKind, int triggerType, std::string directoryName, std::string tagString, bool isBackupSkipped)
{
    struct SnapshotLogBackupInfo reqLogBackupInfo = { outputKind, backupKind, triggerType };

    SerialOutputInfo serialOutput;
    serialOutput.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_RESULT;
    serialOutput.triggerType = triggerType;
    serialOutput.isSuccess = isSuccess;
    serialOutput.tagString = tagString;
    LogdogSerialLogWrite::outputLogBackup(serialOutput);

    
    changeNotificationTrigger(&triggerType);

    
    
    if (triggerType != LDD_TRIGGER_TYPE_DIAG)
    {
        LDD_INFO_LOG("[%s(%d)] Notify Backup Result change trigger type(%d->%d).", __FUNCTION__, __LINE__, triggerType, LDD_TRIGGER_TYPE_EXTDEV);
        triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    }

    
    if (backupKind == LDD_EXT_KIND_BUGREPORT)
    {
        LDD_INFO_LOG("[%s(%d)] Notify Backup Start change backup kind(%d->%d).", __FUNCTION__, __LINE__, backupKind, LDD_EXT_KIND_SNAPSHOT);
        backupKind = LDD_EXT_KIND_SNAPSHOT;
    }
    

    
    bool isShowPopup = false;
    if (VehicleConfigClient::getInstance().isAllLogCollection() ||
        SamFunctionController::getInstance().isSamFunction() ||
        ShipmentLog::isShipmentRequest(&reqLogBackupInfo))
    {
        isShowPopup = true;
    }

#ifdef LDD_POPUP_DISABLE_ON
    isShowPopup = isShowPopup && judgeIfShowPopup(tagString);
#endif

    LDD_INFO_LOG("[%s(%d)] Notify Backup Result.[result:%d, result_ext:%d, outputKind:%d, "
            "backupKind:%d, triggerType:%d, directoryName:%s, showPopup:%d, backupSkipped:%d]",
            __FUNCTION__, __LINE__,
            isSuccess,
            enabledExtraInfo,
            outputKind,
            backupKind,
            triggerType,
            directoryName.c_str(),
            isShowPopup,
            isBackupSkipped);

    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_BACKUP_RESULT;
    ev.isSuccess = isSuccess;
    ev.enabledExtraInfo = enabledExtraInfo;
    ev.outputKind = outputKind;
    ev.kindExtraInfo = backupKind;
    ev.triggerKind = triggerType;
    ev.directoryName = directoryName;
    ev.isShowPopup = isShowPopup;
    ev.isStarted = enabledExtraInfo == 0 ? true : false;
    ev.isBackupSkipped = isBackupSkipped;

    
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
}

void LogBackupManager::changeNotificationTrigger(int* triggerType)
{
    switch (*triggerType)
    {
        case LDD_TRIGGER_TYPE_RESET:
        case LDD_TRIGGER_TYPE_RESET_SANITY:
        case LDD_TRIGGER_TYPE_RESET_KPANIC:
            LDD_INFO_LOG("[%s(%d)] Notify Backup change trigger type(%d->%d).", __FUNCTION__, __LINE__, *triggerType, LDD_TRIGGER_TYPE_RESET);
            *triggerType = LDD_TRIGGER_TYPE_RESET;
            break;

        case LDD_TRIGGER_TYPE_DIAG:
            LDD_INFO_LOG("[%s(%d)] Notify Backup change trigger type(%d->%d).", __FUNCTION__, __LINE__, *triggerType, LDD_TRIGGER_TYPE_DIAG);
            *triggerType = LDD_TRIGGER_TYPE_DIAG;
            break;

        case LDD_TRIGGER_TYPE_EXTDEV:
        case LDD_TRIGGER_TYPE_OTHER:
        case LDD_TRIGGER_TYPE_CYCLICLOG:
        case LDD_TRIGGER_TYPE_TOMBSTONE:
        case LDD_TRIGGER_TYPE_GETSSLOG_COMMAND:
        case LDD_TRIGGER_TYPE_RESOURCE_LOGGER:
        case LDD_TRIGGER_TYPE_GETSCREENCAPTURE:
        case LDD_TRIGGER_TYPE_CRASH:
        default:
            LDD_INFO_LOG("[%s(%d)] Notify Backup change trigger type(%d->%d).", __FUNCTION__, __LINE__, *triggerType, LDD_TRIGGER_TYPE_OTHER);
            *triggerType = LDD_TRIGGER_TYPE_OTHER;
            break;
    }
}

void LogBackupManager::requestScreenCapture(const int outputKind) {
    LDD_INFO_LOG("[%s(%d)] Screencapture Request: outputKind = %d", __FUNCTION__, __LINE__, outputKind);
    if (outputKind == LDD_OUTPUT_KIND_UFS)
    {
        RequestChecker::setRequestScreenCaptureAdb(outputKind);
    }
    else if (outputKind == LDD_OUTPUT_KIND_USB_MEMORY)
    {
        RequestChecker::setRequestScreenCapture(outputKind);
    }
}

}
}
}
