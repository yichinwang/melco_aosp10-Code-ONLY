/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <unistd.h>
#include <utility>

#include "logdogdriver.h"
#include "logdogdDefine.h"
#include "CyclicLogWriteThread.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

#define  TIME500uS   (500000)
#define  TIME1MS     (1000000)
#define  TIME3S      (3000000)
#define  TIME30MS    (30000)

#define MAX_LOOP_CNT    20

/**
 * Constructor
 */
CyclicLogWriteThread::CyclicLogWriteThread()
 : LogWriteThreadBase(LDD_LOG_KIND_CYCLIC, "cycliclogwrite"),
   m_epollFd(-1),
   m_events(nullptr),
   m_eventNum(-1),
   m_lastDeltaSecTime(0),
   m_lastDeltaNanoTime(0)
{
    m_cycliclogFileHeaderMap.clear();
}

/**
 * Destructor
 */
CyclicLogWriteThread::~CyclicLogWriteThread()
{
    delete[] m_events;
    clearData();
}

void CyclicLogWriteThread::initialize()
{
    LogWriteParameter logWriteParam;

    CyclicLogDefTable* cycliclogDefTable = ConfigFileManager::getInstance().getCyclicLogDefTable();
    if (cycliclogDefTable == nullptr)
    {
        LDD_FATAL_LOG("[%s] cyclicLogDefTable is nullptr", __FUNCTION__);
        return;
    }
    const int size = cycliclogDefTable->getRecordSize();

    
    m_events = new epoll_event[size];

    const int epollfd = epoll_create(size);
    if (epollfd == -1)
    {
        LDD_FATAL_LOG("[%s] epoll_create error.", __FUNCTION__, errno);
        return;
    }

    m_epollFd = epollfd;

    
    for (int i = 0 ; i < size ; i++)
    {
        
        int fid = 0;
        cycliclogDefTable->getFuncID(i, &fid);

        std::string dirName = cycliclogDefTable->getFileName(fid);
        if (dirName == LDD_LOGDOG_INTERNAL_LOG_FILENAME)
        {
            
            continue;
        }

        
        logWriteParam.dirName = dirName;

        
        logWriteParam.fileName = std::string(logWriteParam.dirName) + "." + std::string(cycliclogDefTable->getExtension(fid));

        
        logWriteParam.fileSize = cycliclogDefTable->getFileSize(fid) * 1024;

        
        logWriteParam.logKind = cycliclogDefTable->getKind(fid);

        
        logWriteParam.recSize = cycliclogDefTable->getRecSize(fid);

        
        logWriteParam.binaryWriteStartPoint = 0;

        
        std::string buffName(MLD_FILE_PATH);
        buffName += cycliclogDefTable->getName(fid);

        int driverFd = 0;
        for (int j = 0; j < TIME3S; j += TIME30MS) {
            driverFd = open(buffName.c_str(), O_RDONLY);
            if (driverFd >= 0) {
                break;
            }
            usleep(TIME30MS);
        }
        LDD_DEBUG_LOG("[%s] open %s (driverFD:%d)", __FUNCTION__, buffName.c_str(), driverFd);

        if (driverFd  < 0)
        {
            LDD_ERROR_LOG("[%s] failed to open %s (return value:%d) - skipping", __FUNCTION__, buffName.c_str(), driverFd);
            continue;
        }
        
        logWriteParam.volatileFileFullPath = LDD_VOLATILE_MEMORY_PATH + "/" + logWriteParam.fileName;

        
        m_logWriteParamMap.insert(std::make_pair(driverFd, logWriteParam));

        
        if (logWriteParam.logKind != LDD_CLOG_DATA_TYPE_BINARY)
        {
            
            bool retExist = isFileExist(driverFd);

            CyclicLogFileHeader header;
            if (m_logWriteParamMap[driverFd].logKind == LDD_CLOG_DATA_TYPE_VARIABLE)
            {
                setCyclicLogHeaderFile(header, LDD_CYCLICLOG_VERSION, sizeof(CyclicLogFileHeader), driverFd, retExist);
            }
            else
            {
                setCyclicLogHeaderFile(header, LDD_FIXEDCYCLICLOG_VERSION, sizeof(CyclicLogFileHeader), driverFd, retExist, m_logWriteParamMap[driverFd].recSize + LDD_CLOG_FIXED_FOOTER_SIZE);
            }

            if (volatileMemoryEnabled())
            {
                
                if (retExist == false)
                {
                    
                    LogWriteInfo writeInfo;
                    writeInfo.add(0, SEEK_SET, &header, sizeof(CyclicLogFileHeader));

                    unsigned long unusedSize = logWriteParam.fileSize - sizeof(CyclicLogFileHeader);
                    unsigned char* unusedData = new unsigned char[unusedSize];
                    memset(&unusedData[0], 0xFF, unusedSize);
                    writeInfo.add(sizeof(CyclicLogFileHeader), SEEK_SET, &unusedData[0], unusedSize);

                    writeDataVolatile(driverFd, writeInfo);
                    delete[] unusedData;
                }
            }

            
            m_cycliclogFileHeaderMap.insert(std::make_pair(driverFd, header));
        }

        
        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        ev.events = EPOLLIN;
        ev.data.fd = driverFd;

        if (epoll_ctl(m_epollFd, EPOLL_CTL_ADD, driverFd, &ev) == -1)
        {
            LDD_FATAL_LOG("[%s] epoll_ctl error. (driverFd=%d)", __FUNCTION__, driverFd);
        }
    }

    LDD_INFO_LOG("[CyclicLogWriteThread::%s(%d)] epoll_ctl add.", __FUNCTION__, __LINE__);

    
    logTimeDatHeaderWrite();
}

void CyclicLogWriteThread::setCyclicLogHeaderFile(CyclicLogFileHeader& header, const char* logVersion, const int writeStartPoint, const int paramMapKey, const bool fileExist, const int fixedsize)
{
    memset(&header, 0, sizeof(header));
    bool settingFlg = false;

    
    if (fileExist == true)
    {
        
        CyclicLogFileHeader readHeader;
        bool ret_read = readDataVolatile(paramMapKey, &readHeader, sizeof(CyclicLogFileHeader));
        if (ret_read != false)
        {
            memcpy(reinterpret_cast<void*>(&header), reinterpret_cast<void*>(&readHeader),
                sizeof(CyclicLogFileHeader));
            settingFlg = true;
        }
        else
        {
            LDD_WARN_LOG("[%s] cyclic log loading failure.", __FUNCTION__);
        }

        LDD_DEBUG_LOG("[%s] cyclic log reload %s (paramMapKey:%d)", __FUNCTION__, m_logWriteParamMap[paramMapKey].volatileFileFullPath.c_str(), paramMapKey);
    }

    if (settingFlg == false)
    {
        memcpy(&header.version, logVersion, LDD_CYCLICLOG_VERSION_DATA_SIZE);
        header.writeIndex = 0;
        header.write_addr[0] = writeStartPoint;
        header.record_size = fixedsize;
    }
}

void CyclicLogWriteThread::makeLogTimeDat()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    struct timespec ts, tp, tc;
    do {
        clock_gettime(CLOCK_MONOTONIC_RAW, &tp);
        clock_gettime(CLOCK_REALTIME, &ts);
        clock_gettime(CLOCK_MONOTONIC_RAW, &tc);
    } while((unsigned int)(tc.tv_nsec - tp.tv_nsec) > TIME500uS );

    unsigned int tick = (unsigned int) (((unsigned int) tp.tv_sec) * 1000 + (tp.tv_nsec / 1000000));

    unsigned int deltaSecTime = ts.tv_sec - tp.tv_sec;
    unsigned int deltaNanoTime = ts.tv_nsec - tp.tv_nsec;

    std::unique_lock<std::mutex> lk(mtx_logtimedat);

    if (m_lastDeltaSecTime == 0
       || m_lastDeltaSecTime != deltaSecTime
       || m_lastDeltaNanoTime > ( deltaNanoTime + TIME1MS)
       || m_lastDeltaNanoTime < ( deltaNanoTime - TIME1MS)) {

        struct tm time;
        localtime_r(&ts.tv_sec, &time);
        long nsec = ts.tv_nsec;

        LogTimeInfo logTimeDat;
        logTimeDat.year        = time.tm_year + 1900;
        logTimeDat.month       = time.tm_mon + 1;
        logTimeDat.dayofweek   = time.tm_wday;
        logTimeDat.day         = time.tm_mday;
        logTimeDat.hour        = time.tm_hour;
        logTimeDat.minute      = time.tm_min;
        logTimeDat.second      = time.tm_sec;
        logTimeDat.millisecond = (nsec / 1000000);
        logTimeDat.tick        = tick;
        logTimeDat.id          = LDD_LOGTIMEDAT_ID;

        logTimeDatWrite(logTimeDat);
        m_lastDeltaSecTime = deltaSecTime;
        m_lastDeltaNanoTime = deltaNanoTime;

    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void CyclicLogWriteThread::terminate()
{
    delete[] m_events;
    m_events = nullptr;

    clearData();
}

bool CyclicLogWriteThread::logWriteTrigger()
{
    m_eventNum = epoll_wait(m_epollFd, m_events, m_logWriteParamMap.size(), -1);
    if (m_eventNum == -1)
    {
        LDD_FATAL_LOG("[%s] epoll_wait error.", __FUNCTION__);
        return false;
    }

    return (m_eventNum > 0);
}

bool CyclicLogWriteThread::logDataRead(int key)
{
    

    bool ret = false;
    bool searchFlg = false;
    const int fd = key;

    for (int i = 0; i < m_eventNum; ++i)
    {
        if (fd == m_events[i].data.fd)
        {
            searchFlg = true;
            break;
        }
    }

    if ((searchFlg) && (fd != -1))
    {
        clearData();
        int readSize = ioctl(fd, MLD_GET_READ_SIZE);

        if (readSize > 0)
        {
            
            m_data = new unsigned char[readSize];
            m_dataSize = readSize;

            LDD_DEBUG_LOG("[%s] ioctl MLD_GET_READ_SIZE fd:%d readSize:%d", __FUNCTION__, fd, readSize);

            int result = read(fd, m_data, readSize);
            if (result < 0)
            {
                clearData();
                ret = false;
                LDD_ERROR_LOG("[%s] driver read error occurred.", __FUNCTION__);
            }
            else if (!result)
            {
                clearData();
                ret = false;
                LDD_ERROR_LOG("[%s] driver could not read.", __FUNCTION__);
            }
            else
            {
                ret = true;
            }
        }
    }

    return ret;
};

void CyclicLogWriteThread::logDataWrite(const int key)
{
    
    
    if(volatileMemoryEnabled())
    {
        bool ret = writeLogData(key, m_data, m_dataSize);
        if (ret == false)
        {
            LDD_ERROR_LOG("[%s] writing failed.", __FUNCTION__);
        }
    }
    else
    {
        LDD_DEBUG_LOG("[%s] volatile memory inactive. kind[%d]", __FUNCTION__, m_logKind);
    }

    return;
}

void CyclicLogWriteThread::logDataWritePostProcess(int key)
{
    clearData();
}

void CyclicLogWriteThread::clearData()
{
    delete[] m_data;
    m_data = nullptr;
    m_dataSize = 0;
}

bool CyclicLogWriteThread::writeLogData(const int key,
  const unsigned char* logData, const unsigned int logDataSize,
  const bool isLogTimeDatLog)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    CyclicLogRecordBase* cyclicLogData = nullptr;
    CyclicLogFileHeader* pHeader = nullptr;
    bool bRet = true;
    bool isContinuousBinary = false;
    int loop_cnt = 0;

    if (m_logWriteParamMap[key].logKind == LDD_CLOG_DATA_TYPE_BINARY) isContinuousBinary = true;

    if (isContinuousBinary)
    {
        cyclicLogData = new ContinuousBinaryLogRecord(logData, logDataSize, &m_logWriteParamMap[key], pHeader);
    }
    else
    {
        
        auto itr = m_cycliclogFileHeaderMap.find(key);
        pHeader = &itr->second;

        if (!isLogTimeDatLog)
        {
            cyclicLogData = new CyclicLogRecord(logData,
              logDataSize, &m_logWriteParamMap[key], pHeader);
        }
        else
        {
            cyclicLogData = new CyclicLogRecord(logData, logDataSize,
              &m_logWriteParamMap[key], pHeader,
              CyclicLogRecord::WriteMode::LOGTIMEDAT);
        }

      LDD_DEBUG_LOG("[%s] version[%s] write_addr1[%d] write_addr2[%d].", __FUNCTION__, pHeader->version, pHeader->write_addr[0], pHeader->write_addr[1]);
      LDD_DEBUG_LOG("[%s] tail_addr[%d] writeIndex[%d] record_size[%d].", __FUNCTION__, pHeader->tail_addr, pHeader->writeIndex, pHeader->record_size);
    }

    
    
    if (cyclicLogData->isIllegalData())
    {
        bRet = false;
    }
    else
    {
        while( cyclicLogData->isRemaindData() ) 
        {
            
            bool wFlg = false;
            loop_cnt++;

            // *** WorkAround to avoid infinite loop issue ***
            // There is the possibility to stuck on infinite loop at this write operation.
            // When loop_cnt is over MAX_LOOP_CNT(20), break infinite loop.
            if (loop_cnt > MAX_LOOP_CNT)
            {
                LDD_ERROR_LOG("[%s] Retry Max write operation (logDataSize[%d] RemaindData[%d] RemainRecordCount[%d] WriteAddr[%lu] WriteSize[%u] FileName[%s] FileSize[%lu].)",
                        __FUNCTION__, (int)logDataSize, (int)cyclicLogData->getRemaindData(), cyclicLogData->getRemainRecordCount(),
                        cyclicLogData->getWriteAddr(), cyclicLogData->getWriteSize(), m_logWriteParamMap[key].fileName.c_str(), m_logWriteParamMap[key].fileSize);
                return false;
            }

            
            for(int i = cyclicLogData->getRemainRecordCount(); i != 0; i--) 
            {
                LDD_DEBUG_LOG("[%s] WriteAddr[%lu] WriteSize[%u] fileSize[%lu]", __FUNCTION__, cyclicLogData->getWriteAddr(), cyclicLogData->getWriteSize(), m_logWriteParamMap[key].fileSize);

                
                if ( cyclicLogData->getWriteAddr() + cyclicLogData->getWriteSize() <= m_logWriteParamMap[key].fileSize)
                {
                    LDD_DEBUG_LOG("[%s] Write log data", __FUNCTION__);

                    
                    wFlg = true;

                    
                    LogWriteInfo writeInfo;
                    if (!cyclicLogData->getLogWriteInfo(&writeInfo))
                    {
                        LDD_ERROR_LOG("[%s] getLogWriteInfo error", __FUNCTION__);
                        return false;
                    }
                    int writeRes = writeDataVolatile(key, writeInfo);

                    if (writeRes == 1)
                    {
                        LDD_INFO_LOG("[%s] write file create", __FUNCTION__);

                        
                        writeInfo.clear();

                        unsigned long unusedSize = m_logWriteParamMap[key].fileSize - cyclicLogData->getWriteAddr();
                        unsigned char* unusedData = new unsigned char[unusedSize];
                        memset(&unusedData[0], 0xFF, unusedSize);
                        writeInfo.add(cyclicLogData->getWriteAddr(), SEEK_SET, &unusedData[0], unusedSize);
                        writeDataVolatile(key, writeInfo);
                        delete[] unusedData;
                    }
                    else if (writeRes == -1)
                    {
                        if (!cyclicLogData->rollbackLogWriteInfo(writeInfo))
                        {
                            LDD_ERROR_LOG("[%s] rollbackLogWriteInfo error", __FUNCTION__);
                            return false;
                        }
                        usleep(30 * 1000);
                    }

                    if (!isContinuousBinary)
                    {
                        
                        m_cycliclogFileHeaderMap[key] = *pHeader;
                    }

                    break; 
                }

                
                if (cyclicLogData->siftTailRecord())
                {
                    
                    break;
                }
            }

            if (!wFlg) 
            {
                
                cyclicLogData->updateInnerParameter();

                if (!isContinuousBinary)
                {
                    
                    m_cycliclogFileHeaderMap[key] = *pHeader;
                }

                continue;
            }
        }
    }

    
    delete cyclicLogData;

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return bRet;
}

void CyclicLogWriteThread::threadPostProcess()
{
    if (VolatileMemoryManager::getInstance()->isBackupWait())
    {
        VolatileMemoryManager::getInstance()->notifySnapshotLogBackup();
    }
}

void CyclicLogWriteThread::logTimeDatHeaderWrite()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    LogWriteParameter logWriteParam;
    
    logWriteParam.dirName = "";
    
    logWriteParam.fileName = LDD_LOGTIMEDAT_UPDATING_FILE_NAME;
    
    logWriteParam.fileSize = LDD_LOGTIMEDAT_FILE_SIZE;
    
    logWriteParam.logKind = LDD_CLOG_DATA_TYPE_FIXED;
    
    logWriteParam.recSize = LDD_LOGTIMEDAT_RECODE_SIZE;
    
    logWriteParam.binaryWriteStartPoint = 0;
    
    logWriteParam.volatileFileFullPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + logWriteParam.fileName;
    
    m_logWriteParamMap.insert(std::make_pair(LDD_LOGTIMEDAT_ID, logWriteParam));

    
    bool retExist = isFileExist(LDD_LOGTIMEDAT_ID);

    CyclicLogFileHeader header;
    setCyclicLogHeaderFile(header, LDD_FIXEDCYCLICLOG_VERSION,
      sizeof(CyclicLogFileHeader), LDD_LOGTIMEDAT_ID, retExist,
      LDD_LOGTIMEDAT_RECODE_SIZE + LDD_LOGTIMEDAT_FOOTER_SIZE);

    
    m_cycliclogFileHeaderMap.insert(std::make_pair(LDD_LOGTIMEDAT_ID, header));

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void CyclicLogWriteThread::logTimeDatWrite(const struct LogTimeInfo& logTimeDat)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    unsigned char data[sizeof(LogTimeInfo)];
    memcpy(&data[0], &logTimeDat, sizeof(LogTimeInfo));
    bool ret = writeLogData(LDD_LOGTIMEDAT_ID, &data[0],
      LDD_LOGTIMEDAT_RECODE_SIZE + LDD_LOGTIMEDAT_FOOTER_SIZE, true);
    if (ret == false)
    {
        LDD_ERROR_LOG("[%s] writing failed.", __FUNCTION__);
    }
    else
    {
        
        std::string completeFilePath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + LDD_LOGTIMEDAT_FILE_NAME;
        
        
        
        CommandUtil::copyFile(m_logWriteParamMap[LDD_LOGTIMEDAT_ID].volatileFileFullPath, completeFilePath);
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

bool CyclicLogWriteThread::isFileExist(const int paramMapKey)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    bool isFileExist = false;
    struct stat s;
    int ret = stat(m_logWriteParamMap[paramMapKey].volatileFileFullPath.c_str(), &s);
    if (ret == 0)
    {
        isFileExist = true;
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return isFileExist;
}

}
}
}
