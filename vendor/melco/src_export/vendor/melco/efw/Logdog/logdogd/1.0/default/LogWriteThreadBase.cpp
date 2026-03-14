/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"
#include "logdogd.h"

#include "CyclicLogWriteThread.h"
#include "common/StringUtil.h"
#include "LogWriteThreadBase.h"
#include "LogBackupManager.h"

#include <fstream>
#include <sys/file.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogWriteThreadBase::LogWriteThreadBase(LDD_LOG_KIND kind, const std::string &name)
 : ThreadBase(name),
   m_logKind(kind),
   m_dataStr(""),
   m_data(nullptr),
   m_dataSize(0)
{
    setSleepTime(100); 
    m_logWriteParamMap.clear();
}

void LogWriteThreadBase::threadAbort() {
    ThreadBase::threadAbort();
}

void LogWriteThreadBase::threadProc()
{
    
    std::lock_guard<std::mutex> lock(mtx_dataStr);

    if (logWriteTrigger())
    {
        if (isLogWritting())
        {
            for (auto itr = m_logWriteParamMap.begin(); itr != m_logWriteParamMap.end(); ++itr)
            {
                if (logDataRead(itr->first))
                {
                    logDataWrite(itr->first);
                    logDataWritePostProcess(itr->first);
                }
            }
        }
    }

    threadPostProcess();
}


bool LogWriteThreadBase::isLogWritting()
{


    
    if (VolatileMemoryManager::getInstance()->isBackupWait())
    {
        VolatileMemoryManager::getInstance()->notifySnapshotLogBackup();
    }


    return true;
}

bool LogWriteThreadBase::writeDataVolatileSizeCheck(std::string filePath, unsigned long wSize, unsigned long maxSize)
{
    LDD_DEBUG_LOG("[%s] start. wSize[%lu] maxSize[%lu]", __FUNCTION__, wSize, maxSize);

    bool ret = false;

    unsigned long fileSize = CommandUtil::getFileSize(filePath);

    if (fileSize + wSize <= maxSize)
    {
        ret = true;
        LDD_INFO_LOG("[%s] end. return[%d]", __FUNCTION__, ret);
    }

    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, ret);

    return ret;
}






int LogWriteThreadBase::writeDataVolatile(const int key, const LogWriteInfo& logWriteInfo)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int ret = 0;
    const std::string filePath = m_logWriteParamMap[key].volatileFileFullPath;

    FILE* fp = CommandUtil::openFile(filePath, "rb+");
    if (!fp)
    {
        fp = CommandUtil::openFile(filePath, "wb+");
        if (!fp)
        {
            LDD_ERROR_LOG("[%s] end. openFile error.", __FUNCTION__);
            return -1;
        }

        LDD_DEBUG_LOG("[%s] openFile create.", __FUNCTION__);
        ret = 1;
    }
    bool bRet = true;

    
    LDD_DEBUG_LOG("[%s] openFile lock before(fd=%d) fileName[%s].", __FUNCTION__, fileno(fp), filePath.c_str());
    flock(fileno(fp),LOCK_EX);
    LDD_DEBUG_LOG("[%s] openFile lock after (fd=%d) fileName[%s].", __FUNCTION__, fileno(fp), filePath.c_str());

    



    for (int i = 0; i < logWriteInfo.getDataNum(); i++)
    {
        if ((logWriteInfo.getDataAddresses(i) != NULL) && (logWriteInfo.getWriteSizes(i) > 0))
        {
            const bool seek =  (CommandUtil::seekFile(fp, logWriteInfo.getWritePostions(i), logWriteInfo.getWriteOrigins(i)) == 0);
            const unsigned int wirteSize = logWriteInfo.getWriteSizes(i);
            const bool write = (CommandUtil::writeFile(fp, logWriteInfo.getDataAddresses(i), wirteSize) == wirteSize);
            bRet &= (seek & write);
        }
    }

    if (!bRet) ret = -2;

    
    LDD_DEBUG_LOG("[%s] openFile unlock(fd=%d) fileName[%s].", __FUNCTION__, fileno(fp), filePath.c_str());
    flock(fileno(fp),LOCK_UN);

    CommandUtil::closeFile(fp);
    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, ret);

    return ret;
}

bool LogWriteThreadBase::readDataVolatile(const int key, void* data, const unsigned int dataSize)
{
    FILE* const fp = CommandUtil::openFile(m_logWriteParamMap[key].volatileFileFullPath, "rb+");
    if (!fp)
    {
        return false;
    }

    const bool ret = (CommandUtil::readFile(data, dataSize, fp) == 1);

    CommandUtil::closeFile(fp);

    return ret;
}

bool LogWriteThreadBase::volatileMemoryEnabled()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    bool ret = false;
    if (m_logKind == LDD_LOG_KIND_KMSG)
    {
        ret = (ConfigFileManager::getInstance().getLogdogConfig()->getKmsgLogRamSaveEnabled() != 0);
    }
    else if (m_logKind == LDD_LOG_KIND_EVENTLOG)
    {
        ret = (ConfigFileManager::getInstance().getLogdogConfig()->getEventLogRamSaveEnabled() != 0);
    }
    else
    {
        ret = (ConfigFileManager::getInstance().getLogdogConfig()->getCyclicLogRamSaveEnabled() != 0);
    }

    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, ret);

    return ret;
}

unsigned long LogWriteThreadBase::serchWriteStartPoint(const std::string& path, std::string* lastString)
{
    
    unsigned long lastIndex = 0;
    struct stat s;
    int ret = stat(path.c_str(), &s);
    if (ret == 0)
    {
        
        std::ifstream ifs(path.c_str());
        if (!ifs.is_open())
        {
            LDD_WARN_LOG("[%s] log file cannnot open[%s].", __FUNCTION__, path.c_str());
        }
        else
        {
            std::string buff;
            while (std::getline(ifs, buff))
            {
                bool isTerminate = checkTextLogTerminate(buff);

                if (isTerminate == false)
                {
                    
                    lastIndex += buff.length() + 1;
                    if (lastString != nullptr)
                    {
                        *lastString = (buff + "\n");
                    }
                }
                else
                {
                    
                    break;
                }
            }
            LDD_INFO_LOG("[%s] log file exist[%s]. last index[%lu]", __FUNCTION__, path.c_str(), lastIndex);
        }
    }

    return lastIndex;
}

bool LogWriteThreadBase::checkTextLogTerminate(const std::string& str)
{
    bool isTerminate = true;

    int posStart = str.find("[");
    int posEnd = str.find("]");
    LDD_DEBUG_LOG("[%s] posStart[%d] posEnd[%d].", __FUNCTION__, posStart, posEnd);

    
    if ((posStart == LDD_LOG_TICKTIME_START_POS) && (posEnd == LDD_LOG_TICKTIME_END_POS))
    {
        std::string tmpStr = str;
        const std::vector<std::string> vecStr = StringUtil::split(tmpStr, ']');
        std::string strLeft = vecStr[0];
        StringUtil::deleteSpecifiedString(strLeft, "[");
        StringUtil::deleteSpace(strLeft);
        LDD_DEBUG_LOG("[%s] strLeft[%s].", __FUNCTION__, strLeft.c_str());

        float valFloat = 0.0;
        int retConvert = StringUtil::convertValueFromString(strLeft, &valFloat);
        LDD_DEBUG_LOG("[%s] valFloat[%g] retConvert[%d].", __FUNCTION__, valFloat, retConvert);
        if (retConvert == 0)
        {
            
            isTerminate = false;
        }
    }

    return isTerminate;
}


}
}
}
