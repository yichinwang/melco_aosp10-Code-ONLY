/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "LogBackupFileTransferManager.h"
#include "LogBackupManager.h"
#include "SamFunctionController.h"
#include "GetsslogManagerThread.h"
#include "GetScreenCaptureThread.h"
#include "logdogd.h"
#include "common/CommandUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogBackupFileTransferManager* LogBackupFileTransferManager::m_instance = nullptr;

/**
 * Constructor
 */
LogBackupFileTransferManager::LogBackupFileTransferManager()
{
}

/**
 * Destructor
 */
LogBackupFileTransferManager::~LogBackupFileTransferManager()
{
}

/**
 * Getting instance.
 * @return LogBackupFileTransferManager object
 */
LogBackupFileTransferManager* LogBackupFileTransferManager::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new LogBackupFileTransferManager();
    }

    return m_instance;
}

bool LogBackupFileTransferManager::logFileTransfer(TransferFileInfo* info)
{
    bool ret = false;

    if (info->sendType == LDD_SEND_DATA_TYPE_SERIAL)
    {
        
        LDD_DEBUG_LOG("[%s] start send SerialLog", __FUNCTION__);
        ret = logFileTransferForSerial(info);
    }
    else if (info->sendType == LDD_SEND_DATA_TYPE_FILE)
    {
        LDD_INFO_LOG("[%s] start send File", __FUNCTION__);
        ret = logFileTransferForFile(info);
    }
    else
    {
        LDD_ERROR_LOG("[%s] error unknown sendType[%d]", __FUNCTION__, info->sendType);
        info->extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
    }

    return ret;
}

bool LogBackupFileTransferManager::logFileTransferForSerial(TransferFileInfo* info)
{
    bool ret = ExLoggerTransmissionManager::getInstance()->sendDataFile(info);
    return ret;
}

bool LogBackupFileTransferManager::logFileTransferForFile(TransferFileInfo* info)
{
    bool ret = false;

    
    if ( (info->outputKind == LDD_OUTPUT_KIND_STANDARD) ||
         (info->outputKind == LDD_OUTPUT_KIND_EXTERNALLOGGER)
    )
    {
        ret = ExLoggerTransmissionManager::getInstance()->sendDataFile(info);
    }

    
    if ( (info->outputKind == LDD_OUTPUT_KIND_USB_MEMORY) ||
         (info->outputKind == LDD_OUTPUT_KIND_SD_CARD) ||
         ((info->outputKind == LDD_OUTPUT_KIND_STANDARD) && (!ret))
    )
    {
        ret = logFileTransferForFileToExternalDevice(info);
    }

    
    if ( (info->outputKind == LDD_OUTPUT_KIND_UFS) ||
         ((info->outputKind == LDD_OUTPUT_KIND_STANDARD) && (!ret))
    )
    {
        ret = logFileTransferForFileToEmmc(info);
    }

    if (ret == false)
    {
        LDD_WARN_LOG("[%s] transfer failed. fileName[%s] outputkind[%d] triggerType[%d] extInfo[%d]", __FUNCTION__, info->fileName.c_str(), info->outputKind, info->triggerType, info->extInfo);
        
        int fileNum = static_cast<int>(info->filefullPath.size());
        for (int i = 0 ; i < fileNum ; i++)
        {
            CommandUtil::deleteFile(info->filefullPath[i]);
        }
    }

    return ret;
}

bool LogBackupFileTransferManager::logFileTransferForFileToExternalDevice(TransferFileInfo* info)
{
    LDD_INFO_LOG("[%s] start transfer external device memory[%s]", __FUNCTION__, info->fileName.c_str());

    bool ret = false;
    bool isWait = true;

    
    info->extInfo = LDD_MSG_RESULT_SUCCESS;

    
    
    if (info->backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET)
    {
        LDD_INFO_LOG("[%s] Change output kind to eMMC for Snapshot&Logget[%s]", __FUNCTION__, info->fileName.c_str());
        info->outputKind = LDD_OUTPUT_KIND_UFS;
        info->extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
        return false;
    }
    

    
    if ((info->backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET) ||
        ((info->backupKind == LDD_EXT_KIND_SCREENCAPTURE) && (info->triggerType == LDD_TRIGGER_TYPE_EXTDEV)))
    {
        LDD_INFO_LOG("[%s] External device transfer wait flag OFF", __FUNCTION__);
        isWait = false;
    }

    
    std::string extDevPath;
    if (info->triggerType == LDD_TRIGGER_TYPE_EXTDEV)
    {
        
        LDD_INFO_LOG("[%s] External device trigger[%s]", __FUNCTION__, info->fileName.c_str());

        struct stat s;
        int ret_stat = stat(info->extDevPath.c_str(), &s);
        if (ret_stat == 0)
        {
            
            extDevPath = info->extDevPath;
        }
    }
    else
    {
        
        LDD_INFO_LOG("[%s] Not external device trigger[%s]", __FUNCTION__, info->fileName.c_str());

        
        extDevPath = LogBackupManager::getInstance()->getSpecialFilePath(info->outputKind);
    }

    if (!extDevPath.empty())
    {
        
        std::string srcDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + info->fileName;
        ret = SamFunctionController::getInstance().extMemFileExecute(srcDirPath, extDevPath, isWait);

        if (ret != true)
        {
            LDD_WARN_LOG("[%s] Transfer to external device failed.", __FUNCTION__);
            info->extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
        }
    }
    else
    {
        
        LDD_WARN_LOG("[%s] External device is not inserted.", __FUNCTION__);
        info->extInfo = LDD_MSG_RESULT_ERR_NOT_INSERTED;
    }

    
    if (ret)
    {
        if (info->outputKind == LDD_OUTPUT_KIND_STANDARD)
        {
            info->outputKind = LDD_OUTPUT_KIND_USB_MEMORY;
        }
    }

    return ret;
}

bool LogBackupFileTransferManager::logFileTransferForFileToEmmc(TransferFileInfo* info)
{
    LDD_INFO_LOG("[%s] start transfer persistent storage[%s]", __FUNCTION__, info->fileName.c_str());

    bool ret = false;

    
    info->extInfo = LDD_MSG_RESULT_SUCCESS;

    
    if (info->triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND)
    {
        
        std::string responseFileList;

        
        int fileNum = static_cast<int>(info->filefullPath.size());
        for (int i = 0 ; i < fileNum ; i++)
        {
            CommandUtil::moveFile(info->filefullPath[i], LDD_GETSSLOG_COMMAND_SAVE_PATH);
            LDD_INFO_LOG("[%s] Move File[%s -> %s].", __FUNCTION__, info->filefullPath[i].c_str(), LDD_GETSSLOG_COMMAND_SAVE_PATH.c_str());

            
            std::string filename = info->filefullPath[i].substr(info->filefullPath[i].find_last_of("/") + 1);
            LDD_DEBUG_LOG("[%s] File Name[%s].", __FUNCTION__, filename.c_str());

            
            std::string commandPath = LDD_GETSSLOG_COMMAND_SAVE_PATH + "/" + filename;
            LDD_DEBUG_LOG("[%s] Command save path[%s].", __FUNCTION__, commandPath.c_str());

            int retMod = chmod(commandPath.c_str(), S_IRUSR | S_IWUSR | S_IRGRP | S_IWGRP);
            if (retMod != 0)
            {
                LDD_ERROR_LOG("[%s] chmod error.", __FUNCTION__);
            }
            int retOwn = chown(commandPath.c_str(), getuid(), 2000); 
            if (retOwn != 0)
            {
                LDD_ERROR_LOG("[%s] chown error.", __FUNCTION__);
            }

            
            if (!responseFileList.empty())
            {
                responseFileList += "\n";
            }
            responseFileList += filename;
            LDD_INFO_LOG("[%s] Command response path[%s].", __FUNCTION__, responseFileList.c_str());
        }

        
        GetsslogManagerThread::getInstance().setResultToCommand(responseFileList);
        ret = true;
    }
    else if (info->triggerType == LDD_TRIGGER_TYPE_GETSCREENCAPTURE)
    {
        
        if (info->generationNum != 0)
        {
            
            std::string path;
            if (info->backupKind == LDD_EXT_KIND_SCREENCAPTURE)
            {
                path = LDD_PERSISTENT_STORAGE_PATH + "/" + LDD_SCREENCAPTURELOG_DIR_NAME;
                std::string responseFileList;
                int fileNum = static_cast<int>(info->filefullPath.size());
                for (int i = 0 ; i < fileNum ; i++)
                {
                    CommandUtil::moveFile(info->filefullPath[i], LDD_GETSCREENCAPTURE_COMMAND_SAVE_PATH);
                    LDD_INFO_LOG("[%s] Move File[%s -> %s].", __FUNCTION__, info->filefullPath[i].c_str(),
                            LDD_GETSCREENCAPTURE_COMMAND_SAVE_PATH.c_str());


                    std::string filename = info->filefullPath[i].substr(info->filefullPath[i].find_last_of("/") + 1);
                    LDD_DEBUG_LOG("[%s] File Name[%s].", __FUNCTION__, filename.c_str());


                    std::string commandPath = LDD_GETSCREENCAPTURE_COMMAND_SAVE_PATH + "/" + filename;
                    LDD_DEBUG_LOG("[%s] Command save path[%s].", __FUNCTION__, commandPath.c_str());

                    int retMod = chmod(commandPath.c_str(), S_IRUSR | S_IWUSR | S_IRGRP | S_IWGRP);
                    if (retMod != 0)
                    {
                        LDD_ERROR_LOG("[%s] chmod error.", __FUNCTION__);
                    }
                    int retOwn = chown(commandPath.c_str(), getuid(), 2000);
                    if (retOwn != 0)
                    {
                        LDD_ERROR_LOG("[%s] chown error.", __FUNCTION__);
                    }


                    if (!responseFileList.empty())
                    {
                        responseFileList += "\n";
                    }
                    responseFileList += filename;
                    LDD_INFO_LOG("[%s] Command response path[%s].", __FUNCTION__, responseFileList.c_str());
                }
                GetScreenCaptureThread::getInstance().setResultToCommand(responseFileList);
            }
            else
            {
                path = LDD_PERSISTENT_STORAGE_PATH + "/" + LDD_SNAPSHOTLOG_DIR_NAME;
            }


            CommandUtil::createDirectory(path);


            LogBackupManager::getInstance()->generationManagement(path, info->generationNum, info->serialNumber);


            std::string srcDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + info->fileName;
            CommandUtil::moveFile(srcDirPath, path);
            LDD_INFO_LOG("[%s] Move File[%s -> %s].", __FUNCTION__, srcDirPath.c_str(), path.c_str());
            ret = true;
        }
        else
        {
            LDD_WARN_LOG("[%s] generation directory num zero.", __FUNCTION__);
            info->extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
        }


        info->outputKind = LDD_OUTPUT_KIND_UFS;
    }
    else
    {

        if (info->generationNum != 0)
        {

            std::string path;
            if (info->backupKind == LDD_EXT_KIND_SCREENCAPTURE)
            {
                path = LDD_PERSISTENT_STORAGE_PATH + "/" + LDD_SCREENCAPTURELOG_DIR_NAME;
            }
            else
            {
                path = LDD_PERSISTENT_STORAGE_PATH + "/" + LDD_SNAPSHOTLOG_DIR_NAME;
            }

            
            CommandUtil::createDirectory(path);

            
            LogBackupManager::getInstance()->generationManagement(path, info->generationNum, info->serialNumber);

            
            std::string srcDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + info->fileName;
            CommandUtil::moveFile(srcDirPath, path);
            LDD_INFO_LOG("[%s] Move File[%s -> %s].", __FUNCTION__, srcDirPath.c_str(), path.c_str());
            ret = true;
        }
        else
        {
            LDD_WARN_LOG("[%s] generation directory num zero.", __FUNCTION__);
            info->extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
        }

        
        info->outputKind = LDD_OUTPUT_KIND_UFS;
    }

    return ret;
}

}
}
}
