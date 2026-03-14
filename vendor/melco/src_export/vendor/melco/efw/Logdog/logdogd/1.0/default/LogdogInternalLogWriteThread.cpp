
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <unistd.h>
#include <cutils/android_get_control_file.h>
#include <log/log.h>

#include "CyclicLogDefTable.h"
#include "LogdogInternalLogWriteThread.h"
#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "logdogd.h"
#include "LogBackupManager.h"
#include "LogdogInternalLog.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

/**
 * Constructor
 */
LogdogInternalLogWriteThread::LogdogInternalLogWriteThread()
 : LogWriteThreadBase(LDD_LOG_KIND_CYCLIC, "intrlogwrite"),
   m_initialized(false)
{
    setSleepTime(1000); 
}

/**
 * Destructor
 */
LogdogInternalLogWriteThread::~LogdogInternalLogWriteThread()
{
}

void LogdogInternalLogWriteThread::initialize()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    LogWriteParameter logWriteParam;

    CyclicLogDefTable* cycliclogDefTable = ConfigFileManager::getInstance().getCyclicLogDefTable();
    if (cycliclogDefTable == nullptr)
    {
        LDD_FATAL_LOG("[%s] cyclicLogDefTable is nullptr", __FUNCTION__);
        return;
    }
    const int size = cycliclogDefTable->getRecordSize();

    int fid = 0;
    bool isExist = false;
    for (int i = 0 ; i < size ; i++)
    {
        
        cycliclogDefTable->getFuncID(i, &fid);

        
        std::string dirName = cycliclogDefTable->getFileName(fid);
        if (dirName == LDD_LOGDOG_INTERNAL_LOG_FILENAME)
        {
            isExist = true;
            LDD_INFO_LOG("[%s] exist logdogd log param", __FUNCTION__);
            break;
        }
    }

    logWriteParam.fileSize = static_cast<unsigned long>(LDD_DEFAULT_FILESIZE);
    if (isExist)
    {
        
        logWriteParam.dirName = cycliclogDefTable->getFileName(fid);

        
        logWriteParam.fileSize = cycliclogDefTable->getFileSize(fid) * 1024;

        
        logWriteParam.fileName = std::string(logWriteParam.dirName) + "." + std::string(cycliclogDefTable->getExtension(fid));

        m_initialized = true;
    }
    else
    {
        
        LogdogInternalLog::set_logdog_enabled(false);
#if 0
        
        

        
        logWriteParam.dirName = LDD_LOGDOG_INTERNAL_LOG_FILENAME;

        
        logWriteParam.fileSize = 32 * 1024; 

        
        logWriteParam.fileName = std::string(logWriteParam.dirName) + ".LOG";

        LogdogInternalLog::set_logdog_enabled(true);
        m_initialized = true;
#endif
    }
    logWriteParam.recSize = LDD_DEFAULT_RECSIZE;
    logWriteParam.logKind = LDD_CLOG_DATA_TYPE_FIXED;

    logWriteParam.volatileFileFullPath = LDD_VOLATILE_MEMORY_PATH + "/" + logWriteParam.fileName;

    
    logWriteParam.binaryWriteStartPoint = serchWriteStartPoint(logWriteParam.volatileFileFullPath);

    LDD_DEBUG_LOG("dirName[%s].", logWriteParam.dirName.c_str());
    LDD_DEBUG_LOG("fileSize[%lu].", logWriteParam.fileSize);
    LDD_DEBUG_LOG("fileName[%s].", logWriteParam.fileName.c_str());
    LDD_DEBUG_LOG("volatileFileFullPath[%s].", logWriteParam.volatileFileFullPath.c_str());

    
    m_logWriteParamMap.insert(std::make_pair(0, logWriteParam));

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void LogdogInternalLogWriteThread::terminate()
{
}

bool LogdogInternalLogWriteThread::logWriteTrigger()
{
    return LogdogInternalLog::is_logdog_log_string();
}

bool LogdogInternalLogWriteThread::logDataRead(int key)
{
    bool ret = false;
    std::string logBuf;
    LogdogInternalLog::get_logdog_log_string(logBuf);

    if (m_initialized)
    {
        
        m_dataStr = logBuf;
        m_dataSize = logBuf.length();

        
        ret = volatileMemoryEnabled();
        LogdogInternalLog::set_logdog_enabled(ret);
    }
    else
    {
        
        
        abort_ = false;
    }

    return ret;
};

void LogdogInternalLogWriteThread::logDataWrite(const int key)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    if (m_logWriteParamMap[key].binaryWriteStartPoint + m_dataSize <= m_logWriteParamMap[key].fileSize)
    {
        



        LogWriteInfo writeInfo;
        writeInfo.add(m_logWriteParamMap[key].binaryWriteStartPoint, SEEK_SET, m_dataStr.c_str(), m_dataSize);
        writeDataVolatile(key, writeInfo);

        
        m_logWriteParamMap[key].binaryWriteStartPoint += m_dataSize;
    }
    else
    {
        

        unsigned int wDataSize = m_dataSize;
        std::string wDataString;
        bool wFlg = false;

        
        const std::vector<std::string> wString = StringUtil::split(m_dataStr, '\n');

        
        for (auto i = wString.rbegin(), e = wString.rend(); i != e; ++i)
        {


            wDataSize = wDataSize - i->length() - 1; 

            
            if (m_logWriteParamMap[key].binaryWriteStartPoint + wDataSize > m_logWriteParamMap[key].fileSize)
            {
                

                continue;
            }

            
            if (wDataSize == 0) break;

            
            wFlg = true;

            
            wDataString = m_dataStr;
            wDataString.erase( wDataString.begin() + wDataSize, wDataString.end());
            LogWriteInfo writeInfo;
            writeInfo.add(m_logWriteParamMap[key].binaryWriteStartPoint, SEEK_SET, wDataString.c_str(), wDataSize);
            
            writeDataVolatile(key, writeInfo);

            
            m_logWriteParamMap[key].binaryWriteStartPoint += wDataSize;

            
            m_dataStr.erase( m_dataStr.begin(), m_dataStr.begin() + wDataSize);
            m_dataSize = m_dataSize - wDataSize;

            LDD_DEBUG_LOG("[%s] m_dataStr.length[%lu] m_dataSize[%d] str[%s].", __FUNCTION__, m_dataStr.length(), m_dataSize, m_dataStr.c_str());

            
            logDataWrite(key);

            break;
        }

        if (!wFlg)
        {
            
            
            truncate(m_logWriteParamMap[key].volatileFileFullPath.c_str(), m_logWriteParamMap[key].binaryWriteStartPoint);

            
            m_logWriteParamMap[key].binaryWriteStartPoint = 0;

            
            logDataWrite(key);
        }
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void LogdogInternalLogWriteThread::logDataWritePostProcess(int key)
{
    
    m_dataStr = "";
    m_dataSize = 0;
}

void LogdogInternalLogWriteThread::threadPostProcess()
{

}

}
}
}
