/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BufferIDTable.h"
#include "SerialLogDefTable.h"
#include "logdogd.h"
#include "logdogdriverstruct.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

using mitsubishielectric::ahu::logdogconfig::BufferIDTable;

/**
 * Constructor
 */
SerialLogDefTable::SerialLogDefTable()
{
    m_logDefinitionTable.clear();
}

/**
 * Reading config
 * @return 0: success, -1: failure
 */
int SerialLogDefTable::read()
{
    // Record for each function type
    int fidNum = getConfigsNum();
    LDD_INFO_LOG("[%s] Function ID number:%d", __FUNCTION__, fidNum);

    for (int i = 0 ; i < fidNum ; i++)
    {
        auto& fidSet = BufferIDTable::BUFFERID_TABLE[i];
        auto fid = fidSet.fid;
        LDD_DEBUG_LOG("[%s] Function ID:%d", __FUNCTION__, fid);

        // buffId of log
        m_logDefinitionTable[fid].buffId = fidSet.bid;
        LDD_DEBUG_LOG("[%s] buffId of log buffer:%d", __FUNCTION__, m_logDefinitionTable[fid].buffId);

        // name of log
        m_logDefinitionTable[fid].buffName = fidSet.buf_name;
        LDD_DEBUG_LOG("[%s] name of log buffer:%s", __FUNCTION__, m_logDefinitionTable[fid].buffName.c_str());

        // name of log file
        m_logDefinitionTable[fid].fileName = fidSet.file_name;
        LDD_DEBUG_LOG("[%s] name of log file:%s", __FUNCTION__, m_logDefinitionTable[fid].fileName.c_str());

        // extension of log file
        m_logDefinitionTable[fid].extension = fidSet.ext;
        LDD_DEBUG_LOG("[%s] extension of log file:%s", __FUNCTION__, m_logDefinitionTable[fid].extension.c_str());

        // Whether to output LogdogSerial to SnapshotLog flag
        m_logDefinitionTable[fid].isBackupEnabled = fidSet.backup;
        LDD_DEBUG_LOG("[%s] is backup enabled: %d", __FUNCTION__, m_logDefinitionTable[fid].isBackupEnabled);

        // Whether to enable LogdogSerial for each loglevel
        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            m_logDefinitionTable[fid].log_output_enabled[j] = fidSet.log_output_enabled[j];
            LDD_DEBUG_LOG("[%s] is log enabled for level: %d: %d", __FUNCTION__, j, m_logDefinitionTable[fid].isBackupEnabled);
        }

        // log buffer size
        if ((fidSet.buf_size >= LDD_MIN_BUFSIZE) && (fidSet.buf_size <= LDD_MAX_BUFSIZE_SERIAL))
        {
            m_logDefinitionTable[fid].buffSize = fidSet.buf_size;
        }
        else
        {
            // on failure (setting default values)
            LDD_WARN_LOG("[%s] Illegal log buffer size. Setting default value.(FunctionID:%d)", __FUNCTION__, fid);
            m_logDefinitionTable[fid].buffSize = MLD_SERIAL_DEFAULT_BUFF_SIZE;
        }
        LDD_DEBUG_LOG("[%s] log buffer size:%d", __FUNCTION__, m_logDefinitionTable[fidSet.fid].buffSize);
    }

    return 0;
}

/**
 * Getting name of the log file
 * @param[in] funcId - target funcId (key)
 * @return name of the log file
 */
std::string SerialLogDefTable::getFileName(const int funcId)
{
    return m_logDefinitionTable[funcId].fileName;
}

/**
 * Getting name of the log buffer
 * @param[in] funcId - target funcId (key)
 * @return name of the log buffer
 */
const std::string &SerialLogDefTable::getName(const int funcId)
{
    return m_logDefinitionTable[funcId].buffName;
}

/**
 * Getting extention of the log file
 * @param[in] funcId - target funcId (key)
 * @return extention of the log file
 */
std::string SerialLogDefTable::getExtention(const int funcId)
{
    return m_logDefinitionTable[funcId].extension;
}

/**
 * Getting log buffer ID by index. Useful when we are iterating through all configs.
 * @param[in] index - index in m_logDefinitionTable map
 * @return log buffer ID
 */
int SerialLogDefTable::getBuffIdByIndex(const int index)
{
    int fid = 0;
    int result = getFuncID(index, &fid);
    if (result == 0)
    {
        return getBuffId(fid);
    }
    else
    {
        LDD_ERROR_LOG("[%s] failed to get functionID", __FUNCTION__);
        return -1;
    }
}

/**
 * Getting log buffer ID
 * @param[in] funcId - target funcId (key)
 * @return log buffer ID
 */
int SerialLogDefTable::getBuffId(const int funcId)
{
    return m_logDefinitionTable[funcId].buffId;
}

/**
 * Getting log buffer size
 * @param[in] funcId - target funcId (key)
 * @return log buffer size
 */
int SerialLogDefTable::getBuffSize(const int funcId)
{
    return m_logDefinitionTable[funcId].buffSize;
}

/**
 * Check if backup is enabled for given function Id
 * @param[in] funcId - target funcId (key)
 * @return true if log is enabled, false if disabled
 */
bool SerialLogDefTable::isBackupEnabled(const int funcId)
{
    return m_logDefinitionTable[funcId].isBackupEnabled;
}

/**
 * Check if backup is enabled for given function Id
 * @param[in] funcId - target funcId (key)
 * @param[in] type - log type from LDD_LOGLEVEL_POS enum
 * @return '0' means disable. '1' means enable
 */
int SerialLogDefTable::isLogOutputEnabled(const int funcId, const enum LDD_LOGLEVEL_POS type)
{
    if (type < 0 || type >= LDD_LOG_LEVEL_KIND_NUM)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value [type: %d]", __FUNCTION__, type);
        return LDD_DEFAULT_INACTIVE;
    }
    else
    {
        return m_logDefinitionTable[funcId].log_output_enabled[type];
    }
}

/**
 * Judging whether the record is empty
 * @return true: empty, false: not empty
 */
bool SerialLogDefTable::isEmpty()
{
    return m_logDefinitionTable.empty();
}

/**
 * Getting record size
 * @return record size
 */
int SerialLogDefTable::getRecordSize()
{
    return m_logDefinitionTable.size();
}

/**
 * Getting function type ID
 * @param[in] element - target element
 * @param[out] functionType - function type ID
 * @return 0: success, -1: failure
 */
int SerialLogDefTable::getFuncID(const int element, int* functionType)
{
    if (isEmpty())
    {
        LDD_ERROR_LOG("[%s] m_logDefinitionTable is empty.", __FUNCTION__);
        return -1;
    }
    if ((functionType == nullptr)
      || (element >= getRecordSize())
      || (element < 0))
    {
        LDD_ERROR_LOG("[%s] argument illegal", __FUNCTION__);
        return -1;
    }
    auto iter = m_logDefinitionTable.begin();
    iter = std::next(iter, element);
    *functionType = iter->first;
    return 0;
}

int SerialLogDefTable::getConfigsNum()
{
    return sizeof(BufferIDTable::BUFFERID_TABLE) / sizeof(BufferIDTable::BUFFERID_SET);
}

}
}
}