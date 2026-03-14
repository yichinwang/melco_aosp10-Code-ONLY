/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <vector>
#include <sys/file.h>

#include "EventLogWriteThread.h"
#include "common/StringUtil.h"
#include "logdogd.h"
#include "ConfigFileManager.h"
#include "CyclicLogWriteThread.h"
#include "EventLog.h"
#include "LogBackupManager.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


static const std::string LDD_VOLATILE_EVENTLOG_FILE_PATH = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + LDD_EVENTLOG_FILENAME;

static const std::string LDD_VOLATILE_EVENTLOG_DIR_PATH = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + LDD_EVENTLOG_BK_DIRNAME;

static const std::string LDD_EVENTLOG_BK_PATH = LDD_EVENTLOG_BK_BASE_PATH + "/" + LDD_EVENTLOG_BK_DIRNAME;


std::mutex EventLogWriteThread::mtx_eventlog;

/**
 * Constructor
 */
EventLogWriteThread::EventLogWriteThread()
 : LogWriteThreadBase(LDD_LOG_KIND_EVENTLOG, "eventlogwrite")
{
    setSleepTime(100); 
}

/**
 * Destructor
 */
EventLogWriteThread::~EventLogWriteThread()
{
}

void EventLogWriteThread::initialize()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    m_backupNum = ConfigFileManager::getInstance().getLogdogConfig()->getEventLogBackupNum();

    
    if (m_backupNum <= 0)
    {
        LDD_INFO_LOG("[%s(%d)] Backup num is zero. Delete backup file.", __FUNCTION__, __LINE__);
        CommandUtil::deleteFile(LDD_EVENTLOG_BK_PATH);
    }

    LogWriteParameter logWriteParam;

    
    logWriteParam.dirName = "";
    
    logWriteParam.fileName = LDD_EVENTLOG_FILENAME;
    
    int size = ConfigFileManager::getInstance().getLogdogConfig()->getEventLogFileSize() * 1024;
    logWriteParam.fileSize = (((size / LDD_EVENTLOG_RECODE_SIZE) * LDD_EVENTLOG_RECODE_SIZE)  + sizeof(CyclicLogFileHeader));
    
    logWriteParam.logKind = LDD_CLOG_DATA_TYPE_FIXED;
    
    logWriteParam.recSize = LDD_EVENTLOG_RECODE_SIZE;
    
    logWriteParam.binaryWriteStartPoint = 0;
    
    logWriteParam.volatileFileFullPath = LDD_VOLATILE_EVENTLOG_FILE_PATH;
    
    m_logWriteParamMap.insert(std::make_pair(LDD_EVENTLOGDAT_ID, logWriteParam));

    
    bool retExist = isFileExist(logWriteParam.volatileFileFullPath);
    CyclicLogFileHeader header;
    setCyclicLogHeaderFile(header, LDD_FIXEDCYCLICLOG_VERSION, sizeof(CyclicLogFileHeader), LDD_EVENTLOGDAT_ID, retExist, LDD_EVENTLOG_RECODE_SIZE);

    
    m_cycliclogFileHeaderMap.insert(std::make_pair(LDD_EVENTLOGDAT_ID, header));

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

            writeDataVolatile(LDD_EVENTLOGDAT_ID, writeInfo);
            delete[] unusedData;
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::terminate()
{
}

void EventLogWriteThread::backupEventLog()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    if (m_backupNum <= 0)
    {
        LDD_INFO_LOG("[%s(%d)] No backup is performed because the number of backups is zero.", __FUNCTION__, __LINE__);
        return;
    }

    
    bool retExist = isFileExist(LDD_VOLATILE_EVENTLOG_FILE_PATH);
    if (retExist != false)
    {
        
        FILE* fp = CommandUtil::openFile(LDD_VOLATILE_EVENTLOG_FILE_PATH, "rb+");
        if (fp)
        {
            
            LDD_DEBUG_LOG("[%s(%d)] openFile lock before(fd=%d) fileName[%s].", __FUNCTION__, __LINE__, fileno(fp), LDD_VOLATILE_EVENTLOG_FILE_PATH.c_str());
            flock(fileno(fp),LOCK_EX);
            LDD_DEBUG_LOG("[%s(%d)] openFile lock after (fd=%d) fileName[%s].", __FUNCTION__, __LINE__, fileno(fp), LDD_VOLATILE_EVENTLOG_FILE_PATH.c_str());

            
            CommandUtil::createDirectory(LDD_VOLATILE_EVENTLOG_DIR_PATH);
            generateEventLog(fp, LDD_VOLATILE_EVENTLOG_DIR_PATH);

            
            std::string generateFile = LDD_VOLATILE_EVENTLOG_DIR_PATH + "/" + LDD_EVENTLOG_FILENAME;
            struct stat s;
            int ret_stat = stat(generateFile.c_str(), &s);
            if (ret_stat == 0)
            {
                if (s.st_size != 0)
                {
                    
                    std::string eventlogNumber = LogBackupManager::getInstance()->getParamNumber(LDD_PARAM_FILE_LOGDOG_EVENTLOG_NUMBER_KEY);

                    
                    std::string timeString = CommandUtil::getCurrentTimeString();

                    
                    std::string tmpFileName = eventlogNumber + "_" + timeString + "_" + LDD_EVENTLOG_BK_FILENAME;

                    std::string tmpDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName + "/" + tmpFileName;
                    CommandUtil::createDirectory(tmpDirPath);

                    CommandUtil::moveFile(generateFile, tmpDirPath);
                    LDD_INFO_LOG("[%s(%d)] Move file[%s -> %s].", __FUNCTION__, __LINE__, generateFile.c_str(), tmpDirPath.c_str());

                    LDD_DEBUG_LOG("[%s(%d)] EventLog file Compress[%s].", __FUNCTION__, __LINE__, tmpDirPath.c_str());
                    CommandUtil::compressDirectory(LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName, tmpFileName);

                    
                    CommandUtil::deleteFile(tmpDirPath);

                    
                    std::vector<std::string> tmpMoveFilePath = LogBackupManager::getInstance()->createMoveFileList(tmpFileName);

                    
                    CommandUtil::createDirectory(LDD_EVENTLOG_BK_PATH);

                    
                    LogBackupManager::getInstance()->generationManagement(LDD_EVENTLOG_BK_PATH, m_backupNum, eventlogNumber);

                    
                    std::string srcDirPath = LDD_VOLATILE_MEMORY_TEMP_PATH + "/" + tmpFileName;
                    CommandUtil::moveFile(srcDirPath, LDD_EVENTLOG_BK_PATH);
                    LDD_INFO_LOG("[%s(%d)] EventLog file backup[%s -> %s].", __FUNCTION__, __LINE__, srcDirPath.c_str(), LDD_EVENTLOG_BK_PATH.c_str());
                }
                else
                {
                    LDD_INFO_LOG("[%s(%d)] Eventlog file size 0.", __FUNCTION__, __LINE__);
                }
            }
            else
            {
                LDD_WARN_LOG("[%s(%d)] Failed to create Eventlog file for backup.", __FUNCTION__, __LINE__);
            }

            
            CommandUtil::deleteFile(LDD_VOLATILE_EVENTLOG_DIR_PATH);

            
            flock(fileno(fp),LOCK_UN);
            LDD_DEBUG_LOG("[%s(%d)] openFile unlock(fd=%d) fileName[%s].", __FUNCTION__, __LINE__, fileno(fp), LDD_VOLATILE_EVENTLOG_FILE_PATH.c_str());

            
            CommandUtil::closeFile(fp);

            sync();
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::initialState()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    auto itr = m_cycliclogFileHeaderMap.find(LDD_EVENTLOGDAT_ID);
    if (itr != m_cycliclogFileHeaderMap.end())
    {
        
        std::lock_guard<std::mutex> lk(mtx_eventlog);

        CyclicLogFileHeader* pHeader = &itr->second;

        setCyclicLogHeaderFile(*pHeader, LDD_FIXEDCYCLICLOG_VERSION, sizeof(CyclicLogFileHeader), LDD_EVENTLOGDAT_ID, false, LDD_EVENTLOG_RECODE_SIZE);

        
        m_cycliclogFileHeaderMap[LDD_EVENTLOGDAT_ID] = *pHeader;

        if (volatileMemoryEnabled())
        {
            
            bool retExist = isFileExist(m_logWriteParamMap[LDD_EVENTLOGDAT_ID].volatileFileFullPath);
            
            if (retExist == true)
            {
                
                CommandUtil::deleteFile(m_logWriteParamMap[LDD_EVENTLOGDAT_ID].volatileFileFullPath);
                LDD_INFO_LOG("[%s(%d)] Delete old EventLog file.", __FUNCTION__, __LINE__);
            }

            
            LogWriteInfo writeInfo;
            writeInfo.add(0, SEEK_SET, pHeader, sizeof(CyclicLogFileHeader));

            unsigned long unusedSize = m_logWriteParamMap[LDD_EVENTLOGDAT_ID].fileSize - sizeof(CyclicLogFileHeader);
            unsigned char* unusedData = new unsigned char[unusedSize];
            memset(&unusedData[0], 0xFF, unusedSize);
            writeInfo.add(sizeof(CyclicLogFileHeader), SEEK_SET, &unusedData[0], unusedSize);

            writeDataVolatile(LDD_EVENTLOGDAT_ID, writeInfo);
            delete[] unusedData;
        }
    }
    else
    {
        initialize();
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool EventLogWriteThread::logWriteTrigger()
{
    return EventLog::isEventLog();
}

bool EventLogWriteThread::logDataRead(int key)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    bool ret = false;
    std::vector<uint8_t> logBuf;
    EventLog::getEventLog(logBuf);

    if (volatileMemoryEnabled())
    {
        
        int readSize = logBuf.size();

        if (readSize > 0)
        {
            
            m_data = new unsigned char[readSize];
            m_dataSize = readSize;
            memcpy(m_data, &logBuf[0], readSize);

            LDD_DEBUG_LOG("[%s(%d)] readSize[%d]", __FUNCTION__, __LINE__, readSize);

            ret = true;
        }
    }
    else
    {
        LDD_DEBUG_LOG("[%s(%d)] volatile memory inactive. kind[%d]", __FUNCTION__, __LINE__, m_logKind);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
};

void EventLogWriteThread::logDataWrite(const int key)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    std::lock_guard<std::mutex> lk(mtx_eventlog);

    
    auto itr = m_cycliclogFileHeaderMap.find(key);
    CyclicLogFileHeader* pHeader = &itr->second;

    CyclicLogRecordBase* cyclicLogData = new CyclicLogRecord(m_data, m_dataSize,
      &m_logWriteParamMap[key], pHeader, CyclicLogRecord::WriteMode::NO_FOOTER);

    
    if (!cyclicLogData->isIllegalData())
    {
        while ( cyclicLogData->isRemaindData() ) 
        {
            
            bool wFlg = false;

            
            for (int i = cyclicLogData->getRemainRecordCount(); i != 0; i--) 
            {
                LDD_DEBUG_LOG("[%s(%d)] WriteAddr[%lu] WriteSize[%u] fileSize[%lu]", __FUNCTION__, __LINE__, cyclicLogData->getWriteAddr(), cyclicLogData->getWriteSize(), m_logWriteParamMap[key].fileSize);

                
                if ( cyclicLogData->getWriteAddr() + cyclicLogData->getWriteSize() <= m_logWriteParamMap[key].fileSize)
                {
                    LDD_DEBUG_LOG("[%s(%d)] Write log data", __FUNCTION__, __LINE__);

                    
                    wFlg = true;

                    
                    LogWriteInfo writeInfo;
                    cyclicLogData->getLogWriteInfo(&writeInfo);

                    if (writeDataVolatile(key, writeInfo) == 1)
                    {
                        LDD_INFO_LOG("[%s(%d)] write file create", __FUNCTION__, __LINE__);

                        
                        writeInfo.clear();

                        unsigned long unusedSize = m_logWriteParamMap[key].fileSize - cyclicLogData->getWriteAddr();
                        unsigned char* unusedData = new unsigned char[unusedSize];
                        memset(&unusedData[0], 0xFF, unusedSize);
                        writeInfo.add(cyclicLogData->getWriteAddr(), SEEK_SET, &unusedData[0], unusedSize);
                        writeDataVolatile(key, writeInfo);
                        delete[] unusedData;
                    }

                    
                    m_cycliclogFileHeaderMap[key] = *pHeader;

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

                
                m_cycliclogFileHeaderMap[key] = *pHeader;

                continue; 
            }
        }
    }

    
    delete cyclicLogData;

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::logDataWritePostProcess(int key)
{
    
    delete[] m_data;
    m_data = nullptr;
    m_dataSize = 0;
}

void EventLogWriteThread::threadPostProcess()
{

}

bool EventLogWriteThread::isFileExist(const std::string path)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    bool isExist = false;
    struct stat s;
    int ret = stat(path.c_str(), &s);
    if (ret == 0)
    {
        isExist = true;
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return isExist;
}

void EventLogWriteThread::setCyclicLogHeaderFile(CyclicLogFileHeader& header, const char* logVersion, const int writeStartPoint, const int paramMapKey, const bool fileExist, const int fixedsize)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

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
            LDD_WARN_LOG("[%s(%d)] cyclic log loading failure.", __FUNCTION__, __LINE__);
        }

        LDD_INFO_LOG("[%s(%d)] cyclic log reload %s (paramMapKey[%d])", __FUNCTION__, __LINE__, m_logWriteParamMap[paramMapKey].volatileFileFullPath.c_str(), paramMapKey);
    }

    if (settingFlg == false)
    {
        memcpy(&header.version, logVersion, LDD_CYCLICLOG_VERSION_DATA_SIZE);
        header.writeIndex = 0;
        header.write_addr[0] = writeStartPoint;
        header.record_size = fixedsize;
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::snapshotEventLog(const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    bool retExist = isFileExist(LDD_VOLATILE_EVENTLOG_FILE_PATH);
    if (retExist == true)
    {
        LDD_DEBUG_LOG("[%s(%d)] find EventLog.", __FUNCTION__, __LINE__);

        
        FILE* fp = CommandUtil::openFile(LDD_VOLATILE_EVENTLOG_FILE_PATH, "rb+");
        if (fp)
        {
            
            LDD_DEBUG_LOG("[%s(%d)] openFile lock before(fd=%d) fileName[%s].", __FUNCTION__, __LINE__, fileno(fp), LDD_VOLATILE_EVENTLOG_FILE_PATH.c_str());
            flock(fileno(fp),LOCK_EX);
            LDD_DEBUG_LOG("[%s(%d)] openFile lock after (fd=%d) fileName[%s].", __FUNCTION__, __LINE__, fileno(fp), LDD_VOLATILE_EVENTLOG_FILE_PATH.c_str());

            
            CommandUtil::createDirectory(LDD_VOLATILE_EVENTLOG_DIR_PATH);

            
            generateEventLog(fp, LDD_VOLATILE_EVENTLOG_DIR_PATH);

            
            flock(fileno(fp),LOCK_UN);
            LDD_DEBUG_LOG("[%s(%d)] openFile unlock(fd=%d) fileName[%s].", __FUNCTION__, __LINE__, fileno(fp), LDD_VOLATILE_EVENTLOG_FILE_PATH.c_str());

            
            CommandUtil::closeFile(fp);
        }
    }

    
    collectBackupFile(LDD_VOLATILE_EVENTLOG_DIR_PATH);

    std::vector<std::string> logList;
    CommandUtil::getFileList(LDD_VOLATILE_EVENTLOG_DIR_PATH, logList);

    if (logList.size() > 0)
    {
        
        CommandUtil::moveFile(LDD_VOLATILE_EVENTLOG_DIR_PATH, dirPath);
        LDD_INFO_LOG("[%s(%d)] Move file[%s -> %s].", __FUNCTION__, __LINE__, LDD_VOLATILE_EVENTLOG_DIR_PATH.c_str(), dirPath.c_str());
    }
    else
    {
        
        CommandUtil::deleteFile(LDD_VOLATILE_EVENTLOG_DIR_PATH);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::generateEventLog(FILE* fp, const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    int size = ConfigFileManager::getInstance().getLogdogConfig()->getEventLogFileSize() * 1024;
    int fileSize = (((size / LDD_EVENTLOG_RECODE_SIZE) * LDD_EVENTLOG_RECODE_SIZE) + sizeof(CyclicLogFileHeader));

    unsigned char* eventData = new (std::nothrow) unsigned char[fileSize]();
    if (eventData == nullptr) {
        return;
    }

    CyclicLogFileHeader readHeader;
    const bool retHeader = (CommandUtil::readFile(&readHeader, sizeof(CyclicLogFileHeader), fp) == 1);
    if (retHeader == false)
    {
        LDD_WARN_LOG("[%s(%d)] EventLog readFile failed.", __FUNCTION__, __LINE__);
    }

    int offset = (readHeader.writeIndex == 0) ? readHeader.write_addr[0] : readHeader.write_addr[1];
    LDD_DEBUG_LOG("[%s(%d)] offset[%d] readHeader.writeIndex[%d]", __FUNCTION__, __LINE__, offset, readHeader.writeIndex);
    if (readHeader.tail_addr == 0)
    {
        const bool retSeek = CommandUtil::seekFile(fp, sizeof(CyclicLogFileHeader), SEEK_SET);
        if (retSeek != 0)
        {
            LDD_WARN_LOG("[%s(%d)] EventLog seek failed.", __FUNCTION__, __LINE__);
        }
        int dataSize = (offset - sizeof(CyclicLogFileHeader));
        if ((dataSize >= 0) && (dataSize <= fileSize))
        {
            const bool retRead = (CommandUtil::readFile(&eventData[0], dataSize, fp) == 1);
            if (retRead == false)
            {
                LDD_WARN_LOG("[%s(%d)] EventLog readFile failed.", __FUNCTION__, __LINE__);
            }
            writeEventLog(eventData, dataSize, dirPath);
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] dataSize error. dataSize[%d]", __FUNCTION__, __LINE__, dataSize);
        }
    }
    else
    {
        const bool ret_seek = CommandUtil::seekFile(fp, offset, SEEK_SET);
        if (ret_seek != 0)
        {
            LDD_WARN_LOG("[%s(%d)] EventLog seek failed.", __FUNCTION__, __LINE__);
        }
        int dataSize = (fileSize - offset);
        if ((dataSize >= 0) && (dataSize <= fileSize))
        {
            const bool retRead = (CommandUtil::readFile(&eventData[0], dataSize, fp) == 1);
            if (retRead == false)
            {
                LDD_WARN_LOG("[%s(%d)] EventLog readFile failed.", __FUNCTION__, __LINE__);
            }
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] dataSize error. dataSize[%d]", __FUNCTION__, __LINE__, dataSize);
        }

        const bool retSeekAdd = CommandUtil::seekFile(fp, sizeof(CyclicLogFileHeader), SEEK_SET);
        if (retSeekAdd != 0)
        {
            LDD_WARN_LOG("[%s(%d)] EventLog seek failed.", __FUNCTION__, __LINE__);
        }
        int dataSizeAdd = (offset - sizeof(CyclicLogFileHeader));
        if ((dataSizeAdd >= 0) && (dataSize >= 0) && (dataSize < fileSize) && (dataSizeAdd <= fileSize - dataSize))
        {
            const bool retReadAdd = (CommandUtil::readFile(&eventData[dataSize], dataSizeAdd, fp) == 1);
            if (retReadAdd == false)
            {
                LDD_WARN_LOG("[%s(%d)] EventLog readFile failed.", __FUNCTION__, __LINE__);
            }
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] dataSizeAdd error. dataSizeAdd[%d]", __FUNCTION__, __LINE__, dataSizeAdd);
        }

        writeEventLog(eventData, (fileSize - sizeof(CyclicLogFileHeader)), dirPath);
    }

    delete[] eventData;

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::writeEventLog(const unsigned char* data, const unsigned int dataSize, const std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    std::string dstFilePath = dirPath + "/" + LDD_EVENTLOG_FILENAME;

    FILE* fp_w = CommandUtil::openFile(dstFilePath, "w");
    if (fp_w != nullptr)
    {
        unsigned int writeSize = CommandUtil::writeFile(fp_w, data, dataSize);
        LDD_INFO_LOG("[%s(%d)] EventLog create[%s].", __FUNCTION__, __LINE__, dstFilePath.c_str());
        LDD_DEBUG_LOG("[%s] writeSize[%d].", __FUNCTION__, writeSize);
        if (writeSize != dataSize)
        {
            LDD_ERROR_LOG("[%s] writeFile size mismatch. writeSize[%d] dataSize[%d].", __FUNCTION__, writeSize, dataSize);
        }

        CommandUtil::closeFile(fp_w);
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] EventLog create failed.", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void EventLogWriteThread::collectBackupFile(const std::string backupPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    std::vector<std::string> tempLogList;
    CommandUtil::getFileList(LDD_EVENTLOG_BK_PATH, tempLogList);

    int tempLogListNum = static_cast<int>(tempLogList.size());
    LDD_INFO_LOG("[%s(%d)] Backup EVENTLOG num[%d].", __FUNCTION__, __LINE__, tempLogListNum);

    for (int i = 0 ; i < tempLogListNum ; i++)
    {
        std::string collectLog = LDD_EVENTLOG_BK_PATH + "/" + tempLogList[i];

        std::vector<std::string> tempFileList;
        CommandUtil::getFileList(collectLog, tempFileList);

        int tempFileListNum = static_cast<int>(tempFileList.size());
        for (int j = 0 ; j < tempFileListNum ; j++)
        {
            std::string collectFile = collectLog + "/" + tempFileList[j];
            CommandUtil::copyFile(collectFile , backupPath);
            LDD_DEBUG_LOG("[%s(%d)] Copy File[%s->%s].", __FUNCTION__, __LINE__, collectFile.c_str(), backupPath.c_str());
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

}
}
}
