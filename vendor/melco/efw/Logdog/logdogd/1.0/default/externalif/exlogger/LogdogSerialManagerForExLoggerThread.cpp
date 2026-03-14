/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "logdogd.h"
#include "LogdogSerialManagerForExLoggerThread.h"
#include "LogdogSerialManagerThread.h"
#include "LogBackupFileTransferManager.h"
#include "ConfigFileManager.h"
#include "common/CommandUtil.h"
#include "BufferIDConfig.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogdogSerialManagerForExLoggerThread::LogdogSerialManagerForExLoggerThread(int buffId)
 : ThreadBase("serialmanager"),
   m_buffId(buffId),
   m_transferEnabled(false),
   m_initialized(false)
{

    int interval = ConfigFileManager::getInstance().getLogdogConfig()->getExternalLogdogWatchingSerialLogInterval();
    setSleepTime(interval);
    CommandUtil::createDirectory(LDD_EXLOGGER_SERIALLOG_TMP_PATH);
}

void LogdogSerialManagerForExLoggerThread::setTransferEnabled(bool val)
{
    LDD_DEBUG_LOG("[%s(%d)] val=%s", __FUNCTION__, __LINE__, (val ? "true" : "false"));
    if ((m_transferEnabled != val) && !m_transferEnabled)
    {
        
        m_initialized = false;
        LDD_INFO_LOG("[%s(%d)] m_initialized parameter reset.", __FUNCTION__, __LINE__);
    }
    else if ((m_transferEnabled != val) && m_transferEnabled)
    {
        
        LDD_DEBUG_LOG("[%s(%d)] connection status changed: [disconnected]", __FUNCTION__, __LINE__);
    }
    m_transferEnabled = val;
}

void LogdogSerialManagerForExLoggerThread::threadProc()
{
    
    if (isExLoggerConnected())
    {
        bool isFirst = false;
        if (!m_initialized)
        {
            m_initialized = true;
            isFirst = true;
        }

        std::string path = m_filePath + "/";
        int fid = buffIdToFuncId(m_buffId);
        auto logDefTable = ConfigFileManager::getInstance().getSerialLogDefTable();
        path += logDefTable->getFileName(fid);
        path += ".";
        path += logDefTable->getExtention(fid);

        CommandUtil::deleteFile(path);

        int ret = LogdogSerialManagerThread::getInstance().backupLogdogSerialLog(m_filePath, m_buffId, true, isFirst);
        if (ret == -1)
        {
            LDD_ERROR_LOG("[%s(%d)] getLogdogSerialLog error.", __FUNCTION__, __LINE__);
        }
        else if (ret == 1)
        {
            LDD_DEBUG_LOG("[%s(%d)] Serial Log Nothing(not make file).", __FUNCTION__, __LINE__);
        }
        else if (ret == 0)
        {
            
            std::vector<std::string> filePath;
            filePath.push_back(path);

            TransferFileInfo info;
            info.fileName = ""; 
            info.filefullPath = filePath; 
            info.generationNum = 0; 
            info.serialNumber = ""; 
            info.sendType = LDD_SEND_DATA_TYPE_SERIAL;
            info.outputKind = LDD_OUTPUT_KIND_NONE; 
            info.backupKind = LDD_EXT_KIND_NONE; 
            info.triggerType = LDD_TRIGGER_TYPE_NONE; 

            bool result = LogBackupFileTransferManager::getInstance()->logFileTransfer(&info);
            if (!result)
            {
                LDD_DEBUG_LOG("[%s(%d)] LogdogSerial transfer error.", __FUNCTION__, __LINE__);
            }

            
            CommandUtil::deleteFile(path);
        }
        else
        {
            LDD_ERROR_LOG("[%s(%d)] backupLogdogSerialLog return unknown[%d].", __FUNCTION__, __LINE__, ret);
        }
    }
}

}
}
}
