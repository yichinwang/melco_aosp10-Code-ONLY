/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"
#include "logdogd.h"

#include "ContinuousBinaryLogRecord.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


ContinuousBinaryLogRecord::ContinuousBinaryLogRecord(const unsigned char* data, unsigned int dataSize, LogWriteParameter* param, CyclicLogFileHeader* h)
 : CyclicLogRecordBase(data, dataSize, param, h)
{
   
   remainRecordCount = dataSize;
}


bool ContinuousBinaryLogRecord::siftTailRecord()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    bool isTerminate = false;

    if (logWriteParameter->fileSize >= getWriteAddr()) {
        writeSize = logWriteParameter->fileSize - getWriteAddr();
    } else {
        writeSize = 0;
    }

    if (writeSize == 0)
    {
        LDD_DEBUG_LOG("[%s] record Data is Terminate.", __FUNCTION__);
        isTerminate = true;
    }

    LDD_DEBUG_LOG("[%s] end. return[%d]", __FUNCTION__, isTerminate);

    return isTerminate;
}

void ContinuousBinaryLogRecord::updateInnerParameter()
{
    
    setWriteAddr(0);
    writeSize = remainWriteSize;
}


bool ContinuousBinaryLogRecord::getLogWriteInfo(LogWriteInfo *writeInfo)
{
    
    CyclicLogRecordBase::getLogWriteInfo(writeInfo);

    
    remainRecordCount = remainRecordCount - writeSize;

    
    unsigned long tmpWriteSize = getWriteAddr() + writeSize; 
    setWriteAddr(tmpWriteSize); 

    writeSize = remainWriteSize;

    return true;
}

bool ContinuousBinaryLogRecord::rollbackLogWriteInfo(const LogWriteInfo &writeInfo)
{
    CyclicLogRecordBase::rollbackLogWriteInfo(writeInfo);

    int index = writeInfo.getDataNum() - 1;
    if(index >= 0)
    {
        int rollbackSize = writeInfo.getWriteSizes(index);

        unsigned long tmpWriteSize = getWriteAddr() - rollbackSize;
        setWriteAddr(tmpWriteSize);

        writeSize = remainWriteSize;
    }
    return true;
}

}
}
}
