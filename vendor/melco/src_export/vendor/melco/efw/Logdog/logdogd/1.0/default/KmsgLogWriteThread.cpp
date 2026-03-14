/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <unistd.h>
#include <cutils/android_get_control_file.h>
#include <sys/file.h>
#include <algorithm>

#include "KmsgLogWriteThread.h"
#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "logdogd.h"
#include "logdogdDefine.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

const static int LDD_KMSG_SLEEPTIME = 30 * 1000;

KmsgLogWriteThread* KmsgLogWriteThread::mp_instance = nullptr;


KmsgLogWriteThread* KmsgLogWriteThread::getInstance()
{
    if(mp_instance == nullptr)
    {
        mp_instance = new KmsgLogWriteThread();
    }

    return mp_instance;
}

/**
 * Constructor
 */
KmsgLogWriteThread::KmsgLogWriteThread()
 : LogWriteThreadBase(LDD_LOG_KIND_KMSG, "kmsglogwrite"),
   m_accOnLogStr(""),
   m_timeUpdateLogStr(""),
   m_prevOutputLog(""),
   m_startOutputLogIndex(-1)
{
    m_outputList.clear();
    setBeforeRunSleepTime(LDD_KMSG_SLEEPTIME); 
    setSleepTime(LDD_KMSG_SLEEPTIME); 
}

/**
 * Destructor
 */
KmsgLogWriteThread::~KmsgLogWriteThread()
{
}

void KmsgLogWriteThread::initialize()
{
    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] start.", __FUNCTION__);

    LogWriteParameter logWriteParam;

    LogdogConfig* logdogConfig = ConfigFileManager::getInstance().getLogdogConfig();

    
    std::vector<std::string> vec = StringUtil::split(LDD_KMSG_FILENAME, '.');
    logWriteParam.dirName = vec[0];

    
    logWriteParam.fileSize = logdogConfig->getKmsgLogFileSize() * 1024; 

    
    logWriteParam.fileName = LDD_KMSG_FILENAME;

    
    logWriteParam.volatileFileFullPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + logWriteParam.fileName;

    
    logWriteParam.binaryWriteStartPoint = serchWriteStartPoint(logWriteParam.volatileFileFullPath, &m_prevOutputLog);
    logWriteParam.recSize = LDD_DEFAULT_RECSIZE;
    logWriteParam.logKind = LDD_CLOG_DATA_TYPE_FIXED;

    LDD_DEBUG_LOG("dirName[%s].", logWriteParam.dirName.c_str());
    LDD_DEBUG_LOG("fileSize[%lu].", logWriteParam.fileSize);
    LDD_DEBUG_LOG("fileName[%s].", logWriteParam.fileName.c_str());
    LDD_DEBUG_LOG("volatileFileFullPath[%s].", logWriteParam.volatileFileFullPath.c_str());

    
    m_logWriteParamMap.insert(std::make_pair(0, logWriteParam));

    
    if (!m_accOnLogStr.empty())
    {
        
        m_dataStr = m_accOnLogStr + "\n";
        m_dataSize = m_accOnLogStr.length() + 1 + m_dataSize;
    }

    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] end.", __FUNCTION__);
}

void KmsgLogWriteThread::terminate()
{
}

void KmsgLogWriteThread::setAccOnLogStr(struct timespec ts)
{
    struct tm time;
    localtime_r(&ts.tv_sec, &time);
    long msec = ts.tv_nsec / 1000000;

    char buff[1024];
    memset(buff, 0, sizeof(buff));

    
    struct timespec tp;
    clock_gettime(CLOCK_MONOTONIC_RAW, &tp);
    long usec = tp.tv_nsec / 1000;

    snprintf(buff, sizeof(buff), "[%5ld.%06ld] %s %04d-%02d-%02d %02d:%02d:%02d.%03ld",tp.tv_sec, usec, LDD_STR_ACC_ON.c_str(),
        time.tm_year + 1900, time.tm_mon + 1, time.tm_mday, time.tm_hour, time.tm_min, time.tm_sec, msec);
    std::string logStr = std::string(buff);

    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] TimeUpdate:%s", __FUNCTION__, logStr.c_str());
    m_accOnLogStr = logStr;
}

void KmsgLogWriteThread::setTimeUpdateLogStr(struct timespec ts)
{
    setAccOnLogStr(ts);
    m_timeUpdateLogStr = m_accOnLogStr;
}

bool KmsgLogWriteThread::logWriteTrigger()
{
    
    if (!volatileMemoryEnabled())
    {
        return false;
    }

    
    CommandUtil::getDmesgLog(m_outputList);
    int outputListSize = static_cast<int>(m_outputList.size());

    
    if (outputListSize > 0)
    {
        
        if (m_prevOutputLog.empty())
        {
            
            m_startOutputLogIndex = 0;
        }
        else
        {
            
            int index = findLastOfIndex(m_outputList, m_prevOutputLog);
            LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] findIndex return[%d] m_startOutputLogIndex[%d].", __FUNCTION__, index, m_startOutputLogIndex);

            if (index == -1)
            {
                
                m_startOutputLogIndex = 0;
            }
            else
            {
                
                index = outputListSize - index - 1;
                if ((index + 1) == outputListSize)
                {
                    
                    m_startOutputLogIndex = -1;
                    m_outputList.clear();
                }
                else
                {
                    
                    m_startOutputLogIndex = index + 1;
                }
            }
        }
    }
    else
    {
        
        m_startOutputLogIndex = -1;
        m_outputList.clear();
    }

    
    
    return (m_startOutputLogIndex >= 0 || !(m_timeUpdateLogStr.empty()));
}

bool KmsgLogWriteThread::logDataRead(int key)
{
    
    
    
    

    int i = 0;
    std::string strTmp = "\n";
    int outputListSize = static_cast<int>(m_outputList.size());

    
    if(m_startOutputLogIndex >= 0)
    {
        for (i = m_startOutputLogIndex; i < outputListSize; i++)
        {
            if (m_outputList[i].length() == 16)
            {
                
                LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] Find \"\n\" only string. i[%d] strlen[%lu] str[%s]", __FUNCTION__, i, m_outputList[i].length(), m_outputList[i].c_str());
                continue;
            }
            m_dataStr += m_outputList[i];
            m_dataSize += m_outputList[i].length();
        }

        
        m_prevOutputLog = m_outputList[i-1];
    }

    
    if(!m_timeUpdateLogStr.empty())
    {
        LDD_INFO_LOG("[KmsgLogWriteThread::%s] TimeUpdate:%s", __FUNCTION__,m_timeUpdateLogStr.c_str());
        m_dataStr += m_timeUpdateLogStr + "\n";
        m_dataSize += m_timeUpdateLogStr.length() + 1;
        m_timeUpdateLogStr.clear();
    }

    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] m_outputList.size[%d].", __FUNCTION__, outputListSize);
    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] m_prevOutputLog[%s].", __FUNCTION__, m_prevOutputLog.c_str());

    
    m_outputList.clear();

    
    return true;
};

void KmsgLogWriteThread::logDataWrite(const int key)
{
    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] start.", __FUNCTION__);

    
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

            LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] m_dataStr.length[%lu] m_dataSize[%d] str[%s].", __FUNCTION__, m_dataStr.length(), m_dataSize, m_dataStr.c_str());

            
            logDataWrite(key);

            break;
        }

        if (!wFlg)
        {
            
            
            truncate(m_logWriteParamMap[key].volatileFileFullPath.c_str(), m_logWriteParamMap[key].binaryWriteStartPoint);

            
            m_logWriteParamMap[key].binaryWriteStartPoint = 0;

            
            if (!m_accOnLogStr.empty())
            {
                
                m_dataStr = m_accOnLogStr + "\n" + m_dataStr;
                m_dataSize = m_accOnLogStr.length() + 1 + m_dataSize;
            }

            
            logDataWrite(key);
        }
    }

    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] end.", __FUNCTION__);
}

void KmsgLogWriteThread::logDataWritePostProcess(int key)
{
    
    m_dataStr = "";
    m_dataSize = 0;
}

void KmsgLogWriteThread::threadPostProcess()
{
    
    
    
    
    isLogWritting();
}

int KmsgLogWriteThread::findLastOfIndex(std::vector<std::string> vec, std::string value)
{
    int retVal = -1;
    auto iter = std::find(vec.rbegin(), vec.rend(), value);
    size_t index = std::distance( vec.rbegin(), iter );
    if(index != vec.size()) 
    {
        retVal = static_cast<int>(index);
    }

    return retVal;
}


void KmsgLogWriteThread::snapshotKmsgLog(std::string dirPath)
{
    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s(%d)] start.", __FUNCTION__, __LINE__);

    LDD_INFO_LOG("[KmsgLogWriteThread::%s(%d)] Update kmsg.", __FUNCTION__, __LINE__);

    threadProc();

    
    std::string srcFilePath = m_logWriteParamMap[0].volatileFileFullPath;

    
    FILE* fp = CommandUtil::openFile(srcFilePath, "rb+");
    if (fp)
    {
        
        LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] openFile lock before(fd=%d) fileName[%s].", __FUNCTION__, fileno(fp), srcFilePath.c_str());
        flock(fileno(fp),LOCK_EX);
        LDD_DEBUG_LOG("[KmsgLogWriteThread::%s] openFile lock after (fd=%d) fileName[%s].", __FUNCTION__, fileno(fp), srcFilePath.c_str());

        
        CommandUtil::copyFile(srcFilePath, dirPath);
        LDD_DEBUG_LOG("[%s] Copy File[%s -> %s].", __FUNCTION__, srcFilePath.c_str(), dirPath.c_str());

        
        flock(fileno(fp),LOCK_UN);
        LDD_DEBUG_LOG("[%s] openFile unlock(fd=%d) fileName[%s].", __FUNCTION__, fileno(fp), srcFilePath.c_str());

        
        CommandUtil::closeFile(fp);
    }

    LDD_DEBUG_LOG("[KmsgLogWriteThread::%s(%d)] end.", __FUNCTION__, __LINE__);
}

}
}
}
