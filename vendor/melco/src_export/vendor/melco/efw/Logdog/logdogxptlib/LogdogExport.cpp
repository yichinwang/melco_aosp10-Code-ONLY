/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogxptlib"

#include "LogdogExport.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogxptlib {

std::function<bool(void)> LogdogExport::m_isBackupCancelCallback = nullptr;
std::function<std::string(void)> LogdogExport::m_getSerialNumberCallback = nullptr;

bool LogdogExport::isBackupCancel()
{
    bool ret = false;

    if (m_isBackupCancelCallback)
    {
        ret = m_isBackupCancelCallback();
        LDX_INFO_LOG("[LogdogExport::%s(%d)] cancel flag:%d.", __FUNCTION__, __LINE__, ret);
    }

    return ret;
}

std::string LogdogExport::getSerialNumber()
{
    std::string serialNumber;

    if (m_getSerialNumberCallback)
    {
        serialNumber = m_getSerialNumberCallback();
        LDX_INFO_LOG("[LogdogExport::%s(%d)] Serial Number:%s.", __FUNCTION__, __LINE__, serialNumber.c_str());
    }

    return serialNumber;
}

bool LogdogExport::exportLogBackupExecute(std::string srcPath, std::string dstPath, bool isCopy)
{
    bool ret;

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] start.", __FUNCTION__, __LINE__);


    ret = prepareExportLog(srcPath, isCopy);

    if (ret == true)
    {
        if (isBackupCancel())
        {
            LDX_WARN_LOG("[LogdogExport::%s(%d)] cancel flag ON(end preparation).", __FUNCTION__, __LINE__);
            ret = false;
        }
        else
        {
            
            ret = exportLog(dstPath);
        }
    }

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] end(%d).", __FUNCTION__, __LINE__, ret);

    return ret;
}

bool LogdogExport::exportFileExecute(std::string srcPath, std::string dstPath, bool isWait)
{
    bool ret = true;

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] start.", __FUNCTION__, __LINE__);

    std::vector<std::string> exportFileList;
    CommandUtil::getFileList(srcPath, exportFileList);

    int exportFileNum = static_cast<int>(exportFileList.size());
    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] Create export file list(num:%d).", __FUNCTION__, __LINE__, exportFileNum);

    for (int i = 0 ; i < exportFileNum ; i++)
    {
        
        std::string exportFile = srcPath + "/" + exportFileList[i];

        struct stat s_src;
        int ret_stat_src = stat(exportFile.c_str(), &s_src);
        if (ret_stat_src == 0)
        {
            
            if (s_src.st_size == 0)
            {
                
                continue;
            }
            else
            {
                
                CommandUtil::copyFile(exportFile, dstPath);
                LDX_INFO_LOG("[%s] Export File[%s -> %s].", __FUNCTION__, exportFile.c_str(), dstPath.c_str());
            }
        }

        
        std::string transFile = dstPath + "/" + exportFileList[i];

        int retry;
        for (retry = 0 ; retry < LDX_TRANSFER_RETRY_COUNT ; retry++)
        {
            struct stat s_dst;
            int ret_stat_dst = stat(transFile.c_str(), &s_dst);
            if (ret_stat_dst == 0)
            {
                
                if (s_src.st_size == s_dst.st_size)
                {
                    break;
                }

                LDX_DEBUG_LOG("[LogdogExport::%s(%d)] Export File size mismatch(%d:%d).", __FUNCTION__, __LINE__, static_cast<int>(s_src.st_size), static_cast<int>(s_dst.st_size));
            }

            LDX_DEBUG_LOG("[LogdogExport::%s(%d)] Export File transfer wait(%d).", __FUNCTION__, __LINE__, retry+1);
            usleep(100 * 1000);
        }

        if (retry == LDX_TRANSFER_RETRY_COUNT)
        {
            LDX_WARN_LOG("[LogdogExport::%s(%d)] Export File transfer retry over(%s).", __FUNCTION__, __LINE__, exportFileList[i].c_str());
            ret = false;
            break;
        }
    }

    if ((ret == true) && (isWait == true))
    {
        
        LDX_INFO_LOG("[LogdogExport::%s(%d)] Wait Time:%dms", __FUNCTION__, __LINE__, LDX_TRANSFER_SLEEP_TIME_BASE);
        ret = exportSyncWait(dstPath, LDX_TRANSFER_SLEEP_TIME_BASE);
    }

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

int LogdogExport::getAllLogFiles()
{
    LDX_INFO_LOG("[LogdogExport::%s(%d)] All Log.", __FUNCTION__, __LINE__);
    
    return LDX_COLLECT_LOG_ALL;
}

int LogdogExport::getSystemLogFiles()
{
    LDX_INFO_LOG("[LogdogExport::%s(%d)] System Log.", __FUNCTION__, __LINE__);
    
    return LDX_COLLECT_LOG_SYSTEM;
}

bool LogdogExport::prepareExportLog(std::string srcPath, bool isCopy)
{
    bool ret = true;

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] start.", __FUNCTION__, __LINE__);
    LDX_INFO_LOG("[LogdogExport::%s(%d)] Move the log file to the temporary directory.", __FUNCTION__, __LINE__);

    std::vector<std::string> exportLogList;
    CommandUtil::getFileList(srcPath, exportLogList);

    int exportLogListNum = static_cast<int>(exportLogList.size());
    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] Create export list(num:%d).", __FUNCTION__, __LINE__, exportLogListNum);

    
    CommandUtil::createDirectory(LDX_PERSISTENT_STORAGE_TEMP_PATH);

    
    for (int i = 0 ; i < exportLogListNum ; i++)
    {
        std::string copyDirectory = srcPath + "/" + exportLogList[i];

        std::vector<std::string> tempLogList;
        CommandUtil::getFileList(copyDirectory, tempLogList);

        int tempLogListNum = static_cast<int>(tempLogList.size());
        LDX_DEBUG_LOG("[LogdogExport::%s(%d)] %s file Num:%d.", __FUNCTION__, __LINE__, copyDirectory.c_str(), tempLogListNum);

        bool copyFlag = true;
        for (int j = 0 ; j < tempLogListNum ; j++)
        {
            std::string copyLog = copyDirectory + "/" + tempLogList[j];
            CommandUtil::copyFile(copyLog, LDX_PERSISTENT_STORAGE_TEMP_PATH);

            
            std::string tempPath = LDX_PERSISTENT_STORAGE_TEMP_PATH + "/" + tempLogList[j];
            struct stat s;
            int ret_stat = stat(tempPath.c_str(), &s);
            if (ret_stat != 0)
            {
                LDX_WARN_LOG("[LogdogExport::%s(%d)] Copy to temp directory failed[%s]", __FUNCTION__, __LINE__, tempPath.c_str());
                copyFlag = false;
                break;
            }

            LDX_INFO_LOG("[LogdogExport::%s(%d)] Copy File[%s -> %s].", __FUNCTION__, __LINE__, copyLog.c_str(), LDX_PERSISTENT_STORAGE_TEMP_PATH.c_str());
            if (!isCopy)
            {
                LDX_INFO_LOG("[LogdogExport::%s(%d)] Delete File[%s].", __FUNCTION__, __LINE__, copyLog.c_str());
                CommandUtil::deleteFile(copyLog);
            }
        }

        
        if (copyFlag == false)
        {
            ret = false;
            break;
        }

        LDX_INFO_LOG("[LogdogExport::%s(%d)] Successful directories move(%s).", __FUNCTION__, __LINE__, copyDirectory.c_str());

        if (!isCopy) {
            LDX_INFO_LOG("[LogdogExport::%s(%d)] Delete Directoty[%s].", __FUNCTION__, __LINE__, copyDirectory.c_str());
            CommandUtil::deleteFile(copyDirectory);
        }
    }

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

bool LogdogExport::exportLog(std::string dstPath)
{
    bool ret = true;

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] start.", __FUNCTION__, __LINE__);
    LDX_INFO_LOG("[LogdogExport::%s(%d)] Export the log file to External Memory.", __FUNCTION__, __LINE__);

    std::vector<std::string> tempLogList;
    CommandUtil::getFileList(LDX_PERSISTENT_STORAGE_TEMP_PATH, tempLogList);

    int tempLogListNum = static_cast<int>(tempLogList.size());
    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] External Memory export file Num:%d.", __FUNCTION__, __LINE__, tempLogListNum);

    
    int index = getExportIndex(tempLogList);
    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] export index:%d.", __FUNCTION__, __LINE__, index);

    for (int i = index ; i >= 0 ; i--)
    {
        if (isBackupCancel())
        {
            
            LDX_WARN_LOG("[LogdogExport::%s(%d)] cancel flag ON(transferring).", __FUNCTION__, __LINE__);
            ret = false;
            break;
        }

        std::string moveLog = LDX_PERSISTENT_STORAGE_TEMP_PATH + "/" + tempLogList[i];

        ret = exportFileExecute(moveLog, dstPath, false);

        if (ret != true)
        {
            break;
        }

    }

    if ((ret == true) && (index != tempLogListNum -1))
    {
        
        for (int i = tempLogListNum -1 ; i > index ; i--)
        {
            std::string moveLog = LDX_PERSISTENT_STORAGE_TEMP_PATH + "/" + tempLogList[i];

            ret = exportFileExecute(moveLog, dstPath, false);

            if (ret != true)
            {
                break;
            }
        }
    }

    if ((ret == true) && (tempLogListNum > 0))
    {
        
        int waitTime = tempLogListNum * LDX_TRANSFER_ONE_FILE_TIME + LDX_TRANSFER_SLEEP_TIME_BASE;
        LDX_INFO_LOG("[LogdogExport::%s(%d)] Wait Time:%dms", __FUNCTION__, __LINE__, waitTime);
        ret = exportSyncWait(dstPath, waitTime);
    }

    
    if (ret == true)
    {
        LDX_DEBUG_LOG("[LogdogExport::%s(%d)] Delete temp directory.", __FUNCTION__, __LINE__);
        CommandUtil::deleteFile(LDX_PERSISTENT_STORAGE_TEMP_PATH);
    }

    LDX_DEBUG_LOG("[LogdogExport::%s(%d)] end(%d).", __FUNCTION__, __LINE__, ret);

    return ret;
}

int LogdogExport::getExportIndex(std::vector<std::string> exportLogList)
{
    int offset = 0;
    int index = 0;

    int exportLogListNum = static_cast<int>(exportLogList.size());

    if (exportLogListNum > 0)
    {
        
        
        int fileNameLen = static_cast<int>(exportLogList[0].size());
        for (offset = 0 ; offset < fileNameLen ; offset++)
        {
            if (isdigit(exportLogList[0][offset]))
            {
                break;
            }
        }

        LDX_DEBUG_LOG("[LogdogExport::%s(%d)] serial number offset:%d.", __FUNCTION__, __LINE__, offset);

        
        std::string currentSerialNumber = getSerialNumber();

        
        for (index = 0 ; index < exportLogListNum ; index++)
        {
            if (exportLogList[index].compare(offset, 4, currentSerialNumber) > 0)
            {
                if (index == 0)
                {
                    
                    index = exportLogListNum;
                }
                LDX_INFO_LOG("[LogdogExport::%s(%d)] Export start found[%d]:%s", __FUNCTION__, __LINE__, index, exportLogList[index].c_str());
                break;
            }
        }
    }

    
    return index -1;
}

bool LogdogExport::exportSyncWait(std::string dstPath, int waitTime)
{
    bool ret = true;
    int sleepTimeTotal = waitTime;
    struct stat s_dstPath;
    int ret_stat_dstPath;

    
    ret_stat_dstPath = stat(dstPath.c_str(), &s_dstPath);
    if (ret_stat_dstPath == 0)
    {
        
        LDX_INFO_LOG("[LogdogExport::%s(%d)] Logdog Sync Start !", __FUNCTION__, __LINE__);
        sync();
        LDX_INFO_LOG("[LogdogExport::%s(%d)] Logdog Sync End !", __FUNCTION__, __LINE__);
    }

    
    if (!isBackupCancel())
    {
        
        int sleepTime;
        while (sleepTimeTotal > 0)
        {
            
            ret_stat_dstPath = stat(dstPath.c_str(), &s_dstPath);
            if (ret_stat_dstPath != 0)
            {
                LDX_WARN_LOG("[LogdogExport::%s(%d)] Detection of external device eject! [%s]", __FUNCTION__, __LINE__, dstPath.c_str());
                ret = false;
                break;
            }

            if (sleepTimeTotal > LDX_TRANSFER_SEPARATE_TIME)
            {
                sleepTime = LDX_TRANSFER_SEPARATE_TIME;
            }
            else
            {
                sleepTime = sleepTimeTotal;
            }

            usleep(sleepTime * 1000);

            sleepTimeTotal = sleepTimeTotal - sleepTime;
            LDX_DEBUG_LOG("[LogdogExport::%s(%d)] Remaining time:%d", __FUNCTION__, __LINE__, sleepTimeTotal);

            
            if (isBackupCancel())
            {
                
                LDX_WARN_LOG("[LogdogExport::%s(%d)] cancel flag ON(during sleep).", __FUNCTION__, __LINE__);
                ret = false;
                break;
            }
        }
    }
    else
    {
        LDX_WARN_LOG("[LogdogExport::%s(%d)] cancel flag ON(export wait).", __FUNCTION__, __LINE__);
        ret = false;
    }

    return ret;
}

extern "C" {
    void addIsBackupCancelCallback(std::function<bool(void)> f)
    {
        return LogdogExport::addIsBackupCancelCallback(f);
    }

    void addGetSerialNumberCallback(std::function<std::string(void)> f)
    {
        return LogdogExport::addGetSerialNumberCallback(f);
    }

    bool exportLogBackupExecute(std::string srcPath, std::string dstPath, bool isCopy)
    {
        return LogdogExport::exportLogBackupExecute(srcPath, dstPath, isCopy);
    }

    bool exportFileExecute(std::string srcPath, std::string dstPath, bool isWait)
    {
        return LogdogExport::exportFileExecute(srcPath, dstPath, isWait);
    }

    int getAllLogFiles()
    {
        return LogdogExport::getAllLogFiles();
    }

    int getSystemLogFiles()
    {
        return LogdogExport::getSystemLogFiles();
    }
}

}
}
}
