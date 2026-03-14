/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"
#include "logdogd.h"

#include "LogWriteInfo.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


LogWriteInfo::LogWriteInfo()
 : dataNum(0)
{
    writePostions.clear();
    writeOrigins.clear();
    dataAddresses.clear();
    writeSizes.clear();
}

LogWriteInfo::~LogWriteInfo()
{
    writePostions.clear();
    writeOrigins.clear();
    dataAddresses.clear();
    writeSizes.clear();
}

void LogWriteInfo::add(const int writePos, const int writeOrigin, const void* dataAddr, const int dataSize)
{
    LDD_DEBUG_LOG("[%s] start. writePos[%d] writeOrigin[%d] dataSize[%d] dataNum[%d]", __FUNCTION__, writePos, writeOrigin, dataSize, dataNum);

    writePostions.push_back(writePos);
    writeOrigins.push_back(writeOrigin);
    dataAddresses.push_back(dataAddr);
    writeSizes.push_back(dataSize);
    dataNum++;

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void LogWriteInfo::clear()
{
    writePostions.clear();
    writeOrigins.clear();
    dataAddresses.clear();
    writeSizes.clear();
    dataNum = 0;
}

int LogWriteInfo::getWritePostions(int index) const
{
    if (index >= writePostions.size() || index < 0)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value [index: %d]", __FUNCTION__, index);
        return 0;
    }
    else
    {
        return writePostions[index];
    }
}

int LogWriteInfo::getWriteOrigins(int index) const
{
    if (index >= writeOrigins.size() || index < 0)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value [index: %d]", __FUNCTION__, index);
        return SEEK_SET;
    }
    else
    {
        return writeOrigins[index];
    }
}

const void* LogWriteInfo::getDataAddresses(int index) const
{
    if (index >= dataAddresses.size() || index < 0)
    {
        LDD_ERROR_LOG("[%s] Illegal input argument value [index: %d]", __FUNCTION__, index);
        return nullptr;
    }
    else
    {
        return dataAddresses[index];
    }
}

unsigned int LogWriteInfo::getWriteSizes(int index) const
{
    if (index >= writeSizes.size() || index < 0)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value [index: %d]", __FUNCTION__, index);
        return 0;
    }
    else
    {
        return writeSizes[index];
    }
}
}
}
}
