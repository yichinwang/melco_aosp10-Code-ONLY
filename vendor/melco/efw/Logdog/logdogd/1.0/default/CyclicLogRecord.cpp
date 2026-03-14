/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"
#include "logdogd.h"

#include <limits.h>
#include "CyclicLogRecord.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


CyclicLogRecord::CyclicLogRecord(const unsigned char* data,
  unsigned int dataSize, LogWriteParameter* param,
  CyclicLogFileHeader* h, WriteMode writeMode)
 : CyclicLogRecordBase(data, dataSize, param, h),
   m_writeMode(writeMode)
{
    if ((logWriteParameter != nullptr) && (header != nullptr)) {
        initScanningRecInfo();
        illegalData = !checkRecordData();
    } else {
        illegalData = true;
    }
}


bool CyclicLogRecord::siftTailRecord()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    bool isTerminate = false;

    writeSize -= scanningRecInfo.dataSize;

    if (writeSize == 0)
    {
        LDD_DEBUG_LOG("[%s] record Data is Terminate.", __FUNCTION__);
        isTerminate = true;
    }
    else
    {
        scanningRecInfo.searchTailOfs -= scanningRecInfo.dataSize;
        scanningRecInfo.dataSize = getRecordDataSize();
        scanningRecInfo.reverseIndex++;
    }

    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, isTerminate);

    return isTerminate;
}

void CyclicLogRecord::updateInnerParameter()
{
    
    header->tail_addr = getWriteAddr();

    
    setWriteAddr(headerSize);

    
    initScanningRecInfo();

    writeSize = remainWriteSize;
}


bool CyclicLogRecord::getLogWriteInfo(LogWriteInfo *writeInfo)
{

    if (!CyclicLogRecordBase::getLogWriteInfo(writeInfo))
    {
        return false;
    }

    if (remainRecordCount < scanningRecInfo.reverseIndex)
    {
        return false;
    }
    // record count to be written at the write operation
    writeRecordCount = remainRecordCount - (scanningRecInfo.reverseIndex - 1);

    // remaining record count after write operation
    remainRecordCount = scanningRecInfo.reverseIndex - 1;


    unsigned long tmpWriteSize = getWriteAddr() + writeSize;
    header->writeIndex ^= 1;
    setWriteAddr(tmpWriteSize);
    writeInfo->add(0, SEEK_SET, header, headerSize);

    writeSize = remainWriteSize;

    initScanningRecInfo();

    return true;
}

bool CyclicLogRecord::rollbackLogWriteInfo(const LogWriteInfo &writeInfo)
{
    // we need the last but one item because the last was added by getLogWriteInfo (refer to the following line):
    // writeInfo->add(0, SEEK_SET, header, headerSize);
    int index = writeInfo.getDataNum() - 2;
    if(index >= 0)
    {
        int rollbackSize = writeInfo.getWriteSizes(index);

        if ((remainWriteSize > (UINT_MAX - rollbackSize)) || (writeDataOfs < rollbackSize))
        {
            return false;
        }

        remainWriteSize += rollbackSize;
        writeDataOfs -= rollbackSize;

        // remainrecordcount should be rolled back with writeRecordCount
        // writerecordcount is the record count that failed to write
        if ((remainRecordCount > (UINT_MAX - writeRecordCount)) )
        {
            return false;
        }
        remainRecordCount += writeRecordCount;

        unsigned long tmpWriteSize = getWriteAddr() - rollbackSize;
        header->writeIndex ^= 1;
        setWriteAddr(tmpWriteSize);

        writeSize = remainWriteSize;
        initScanningRecInfo();
    }
    return true;
}

unsigned int CyclicLogRecord::getRecordDataSize(int addr)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    unsigned int retVal = 0;

    if (logWriteParameter->logKind == LDD_CLOG_DATA_TYPE_VARIABLE)
    {
        if (addr < sizeof(unsigned int) || logDataSize == 0
            || addr > logDataSize - sizeof(unsigned int))
        {
            if (logDataSize > 0 &&
                (scanningRecInfo.searchTailOfs >= 0
                    && scanningRecInfo.searchTailOfs <= logDataSize - sizeof(unsigned int)))
            {
                if (addr != -1) // addr == -1 is expected value
                {
                    LDD_WARN_LOG("[%s] Possible out of bounds read operation (index correction): "
                        "addr = %d -> %d", __FUNCTION__,
                        addr, scanningRecInfo.searchTailOfs);
                }
                addr = scanningRecInfo.searchTailOfs;
            }
            else
            {
                LDD_WARN_LOG("[%s] Possible out of bounds read operation (fail): logDataSize = %u,"
                    "addr = %d, searchTailOfs = %d", __FUNCTION__, logDataSize,
                    addr, scanningRecInfo.searchTailOfs);
                return 0;
            }
        }
        memcpy(&retVal, &logData[addr], sizeof(unsigned int));
    }
    else if (logWriteParameter->logKind == LDD_CLOG_DATA_TYPE_FIXED)
    {
        retVal = logWriteParameter->recSize;
        switch (m_writeMode)
        {
            case WriteMode::REGULAR:
                retVal += LDD_CLOG_FIXED_FOOTER_SIZE;
                break;
            case WriteMode::NO_FOOTER:
                break;
            case WriteMode::LOGTIMEDAT:
                retVal += LDD_LOGTIMEDAT_FOOTER_SIZE;
                break;
        }
    }

    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, retVal);

    return retVal;
}


bool CyclicLogRecord::checkRecordData()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    bool retVal = true;
    int recDataTailOfs = logWriteParameter->logKind == LDD_CLOG_DATA_TYPE_VARIABLE ? scanningRecInfo.searchTailOfs : -1;
    unsigned int recDataSize = scanningRecInfo.dataSize;
    int reminDataSize = logDataSize;

    LDD_DEBUG_LOG("[%s] recDataTailOfs[%d] recDataSize[%d] reminDataSize[%d]", __FUNCTION__, recDataTailOfs, recDataSize, reminDataSize);

    
    while(reminDataSize > 0)
    {
        if (recDataSize + headerSize > logWriteParameter->fileSize)
        {
            
            
            LDD_FATAL_LOG("[%s] RecordData Illegal recDataSize+headerSize[%d]. fileSize[%lu]", __FUNCTION__, recDataSize + headerSize, logWriteParameter->fileSize);
            reminDataSize = -1;
            break;
        }

        if (recDataSize == 0)
        {
            LDD_FATAL_LOG("[%s][%s] RecordData Illegal state (recDataSize == 0) & reminDataSize[%d]", __FUNCTION__, logWriteParameter->fileName.c_str(), reminDataSize);
            reminDataSize = -1;
            break;
        }

        reminDataSize -= recDataSize;
        if (reminDataSize > 0)
        {
            if (logWriteParameter->logKind == LDD_CLOG_DATA_TYPE_VARIABLE) recDataTailOfs -= recDataSize;

            
            recDataSize = getRecordDataSize(recDataTailOfs);
        }
        else
        {
            recDataTailOfs = 0;
            recDataSize = 0;
        }

        
        remainRecordCount++;

        LDD_DEBUG_LOG("[%s] recDataTailOfs[%d] recDataSize[%d] reminDataSize[%d] remainRecordCount[%d]", __FUNCTION__, recDataTailOfs, recDataSize, reminDataSize, remainRecordCount);
    }

    
    if (reminDataSize != 0)
    {
        LDD_FATAL_LOG("[%s] RecordData Illegal Check Error", __FUNCTION__);
        
        remainRecordCount = 0;
        retVal = false;
    }

    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, retVal);

    return retVal;

}

void CyclicLogRecord::initScanningRecInfo()
{
    scanningRecInfo.searchTailOfs = logDataSize - 4;
    scanningRecInfo.dataSize = getRecordDataSize();
    scanningRecInfo.reverseIndex = 1;
}


}
}
}
