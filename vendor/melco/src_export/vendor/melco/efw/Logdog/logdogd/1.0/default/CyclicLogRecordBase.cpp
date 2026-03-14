/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"
#include "logdogd.h"

#include <limits.h>
#include "CyclicLogRecordBase.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


CyclicLogRecordBase::CyclicLogRecordBase(const unsigned char* data, unsigned int dataSize, LogWriteParameter* param, CyclicLogFileHeader* h)
 : logData(data),
   logDataSize(dataSize),
   logWriteParameter(param),
   header(h),
   remainWriteSize(logDataSize),
   writeSize(logDataSize)
{
   headerSize = sizeof(CyclicLogFileHeader);
}


bool CyclicLogRecordBase::getLogWriteInfo(LogWriteInfo *writeInfo)
{
    if (writeDataOfs >= logDataSize || (writeDataOfs + writeSize) > logDataSize)
    {
        LDD_WARN_LOG("[%s] Illegal write! Out of bounds. [writeDataOfs: %d; logDataSize: %d; writeSize: %d]",
            __FUNCTION__, writeDataOfs, logDataSize, writeSize);
        return false;
    }
    else
    {
        writeInfo->add(getWriteAddr(), SEEK_SET, &logData[writeDataOfs], writeSize);
        remainWriteSize -= writeSize;
        writeDataOfs += writeSize;
    }

    return true;
}

bool CyclicLogRecordBase::rollbackLogWriteInfo(const LogWriteInfo &writeInfo)
{
    int index = writeInfo.getDataNum() - 1;
    if(index >= 0)
    {
        int rollbackSize = writeInfo.getWriteSizes(index);

        if ((remainWriteSize > (UINT_MAX - rollbackSize)) || (writeDataOfs < rollbackSize))
        {
            return false;
        }

        remainWriteSize += rollbackSize;
        writeDataOfs -= rollbackSize;
    }

    return true;
}

}
}
}
