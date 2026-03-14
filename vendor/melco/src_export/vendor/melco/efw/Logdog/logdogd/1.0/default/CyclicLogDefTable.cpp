/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "FunctionIDTable.h"
#include "CyclicLogDefTable.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

using mitsubishielectric::ahu::logdogconfig::FunctionIDTable;

/**
 * Constructor
 */
CyclicLogDefTable::CyclicLogDefTable()
{
    m_logDefinitionTable.clear();
}

/**
 * Destructor
 */
CyclicLogDefTable::~CyclicLogDefTable()
{
}

/**
 * Reading file
 * @return 0: success, -1: failure
 */
int CyclicLogDefTable::read()
{
    // Record for each function type
    int fidNum = sizeof(FunctionIDTable::FUNCTIONID_TABLE) / sizeof(FunctionIDTable::FUNCTIONID_SET);
    LDD_INFO_LOG("[%s] Function ID number:%d", __FUNCTION__, fidNum);

    for (int i = 0 ; i < fidNum ; i++)
    {
        FunctionIDTable::FUNCTIONID_SET fidSet = FunctionIDTable::FUNCTIONID_TABLE[i];
        LDD_DEBUG_LOG("[%s] Function ID:%d", __FUNCTION__, fidSet.fid);

        // file name
        m_logDefinitionTable[fidSet.fid].name = fidSet.buf_name;
        LDD_DEBUG_LOG("[%s] file name:%s", __FUNCTION__, m_logDefinitionTable[fidSet.fid].name.c_str());

        // log buffer size
        if ((fidSet.buf_size >= LDD_MIN_BUFSIZE) && (fidSet.buf_size <= LDD_MAX_BUFSIZE))
        {
            m_logDefinitionTable[fidSet.fid].bufSize = fidSet.buf_size;
        }
        else
        {
            // on failure (setting default values)
            LDD_WARN_LOG("[%s] Illegal log buffer size. Setting default value.(FunctionID:%d)", __FUNCTION__, fidSet.fid);
            m_logDefinitionTable[fidSet.fid].bufSize = LDD_DEFAULT_BUFSIZE;
        }
        LDD_DEBUG_LOG("[%s] log buffer size:%d", __FUNCTION__, m_logDefinitionTable[fidSet.fid].bufSize);

        // type of data structure
        if ((fidSet.log_type >= LDD_MIN_KIND) && (fidSet.log_type <= LDD_MAX_KIND))
        {
            m_logDefinitionTable[fidSet.fid].kind = fidSet.log_type;
        }
        else
        {
            // on failure (setting default values)
            LDD_WARN_LOG("[%s] Illegal type of data structure. Setting default value.(FunctionID:%d)", __FUNCTION__, fidSet.fid);
            m_logDefinitionTable[fidSet.fid].kind = LDD_DEFAULT_KIND;
        }
        LDD_DEBUG_LOG("[%s] type of data structure:%d", __FUNCTION__, m_logDefinitionTable[fidSet.fid].kind);

        // size of the fixed data
        if ((fidSet.fixed_size >= LDD_MIN_RECSIZE) && (fidSet.fixed_size <= LDD_MAX_RECSIZE))
        {
            m_logDefinitionTable[fidSet.fid].recSize = fidSet.fixed_size;
        }
        else
        {
            // on failure (setting default values)
            LDD_WARN_LOG("[%s] Illegal size of the fixed data. Setting default value.(FunctionID:%d)", __FUNCTION__, fidSet.fid);
            m_logDefinitionTable[fidSet.fid].recSize = static_cast<int>(LDD_DEFAULT_RECSIZE);
        }
        LDD_DEBUG_LOG("[%s] size of the fixed data:%d", __FUNCTION__, m_logDefinitionTable[fidSet.fid].recSize);

        // name of log file
        m_logDefinitionTable[fidSet.fid].fileName = fidSet.file_name;
        LDD_DEBUG_LOG("[%s] name of log file:%s", __FUNCTION__, m_logDefinitionTable[fidSet.fid].fileName.c_str());

        // extension
        m_logDefinitionTable[fidSet.fid].extension = fidSet.ext;
        LDD_DEBUG_LOG("[%s] extension:%s", __FUNCTION__, m_logDefinitionTable[fidSet.fid].extension.c_str());

        // file size
        if ((fidSet.file_size >= LDD_MIN_FILESIZE) && (fidSet.file_size <= LDD_MAX_FILESIZE))
        {
            m_logDefinitionTable[fidSet.fid].fileSize = fidSet.file_size;
        }
        else
        {
            // on failure (setting default values)
            LDD_WARN_LOG("[%s] Illegal file size. Setting default value.(FunctionID:%d)", __FUNCTION__, fidSet.fid);
            m_logDefinitionTable[fidSet.fid].fileSize = LDD_DEFAULT_FILESIZE;
        }
        LDD_DEBUG_LOG("[%s] file size:%d", __FUNCTION__, m_logDefinitionTable[fidSet.fid].fileSize);

        // Cyclic log output active/inactive
        if ((fidSet.whole == LDD_DEFAULT_INACTIVE) || (fidSet.whole == LDD_DEFAULT_ACTIVE))
        {
            m_logDefinitionTable[fidSet.fid].outputEnabled = fidSet.whole;
        }
        else
        {
            // on failure (setting default values)
            LDD_WARN_LOG("[%s] Illegal Cyclic log output active/inactive. Setting default value.(FunctionID:%d)", __FUNCTION__, fidSet.fid);
            m_logDefinitionTable[fidSet.fid].outputEnabled = LDD_DEFAULT_ACTIVE;
        }
        LDD_DEBUG_LOG("[%s] Cyclic log output active/inactive:%d", __FUNCTION__, m_logDefinitionTable[fidSet.fid].outputEnabled);

        // Cyclic log output log level
        for (int j = 0 ; j < LDD_LOG_LEVEL_KIND_NUM ; j++)
        {
            if ((fidSet.log_output_enabled[j] == LDD_DEFAULT_INACTIVE) || (fidSet.log_output_enabled[j] == LDD_DEFAULT_ACTIVE))
            {
                m_logDefinitionTable[fidSet.fid].outputLevel[j] = fidSet.log_output_enabled[j];
            }
            else
            {
                // on failure (setting default values)
                LDD_WARN_LOG("[%s] Illegal Cyclic log output log level[%d]. Setting default value.(FunctionID:%d)", __FUNCTION__, j, fidSet.fid);
                m_logDefinitionTable[fidSet.fid].outputLevel[j] = LDD_DEFAULT_ACTIVE;
            }
            LDD_DEBUG_LOG("[%s] Cyclic log output log level[%d]:%d", __FUNCTION__, j, m_logDefinitionTable[fidSet.fid].outputLevel[j]);
        }

        // Cyclic log backup trigger log level
        for (int j = 0 ; j < LDD_LOG_LEVEL_KIND_NUM ; j++)
        {
            if ((fidSet.backup_trigger_enabled[j] == LDD_DEFAULT_INACTIVE) || (fidSet.backup_trigger_enabled[j] == LDD_DEFAULT_ACTIVE))
            {
                m_logDefinitionTable[fidSet.fid].triggerLevel[j] = fidSet.backup_trigger_enabled[j];
            }
            else
            {
                // on failure (setting default values)
                LDD_WARN_LOG("[%s] Illegal Cyclic log backup trigger log level[%d]. Setting default value.(FunctionID:%d)", __FUNCTION__, j, fidSet.fid);
                if (j <= LDD_LOGLEVEL_POS_WARN)
                {
                    m_logDefinitionTable[fidSet.fid].triggerLevel[j] = LDD_DEFAULT_ACTIVE;
                }
                else
                {
                    m_logDefinitionTable[fidSet.fid].triggerLevel[j] = LDD_DEFAULT_INACTIVE;
                }
            }
            LDD_DEBUG_LOG("[%s] Cyclic log backup trigger log level[%d]:%d", __FUNCTION__, j, m_logDefinitionTable[fidSet.fid].triggerLevel[j]);
        }
    }

    return 0;
}

/**
 * Judging whether the record is empty
 * @return true: empty, false: not empty
 */
bool CyclicLogDefTable::isEmpty()
{
    return m_logDefinitionTable.empty();
}

/**
 * Getting record size
 * @return record size
 */
int CyclicLogDefTable::getRecordSize()
{
    return m_logDefinitionTable.size();
}

/**
 * Getting function type ID
 * @param[in] element - target element
 * @param[out] functionType - function type ID
 * @return 0: success, -1: failure
 */
int CyclicLogDefTable::getFuncID(const int element, int* functionType)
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

/**
 * Getting filename indicating the function type
 * @param[in] key - target key
 * @return filename indicating the function type
 */
std::string CyclicLogDefTable::getName(const int key)
{
    return m_logDefinitionTable[key].name;
}

/**
 * Getting log buffer size
 * @param[in] key - target key
 * @return log buffer size
 */
int CyclicLogDefTable::getBufSize(const int key)
{
    return m_logDefinitionTable[key].bufSize;
}

/**
 * Getting type of data structure
 * @param[in] key - target key
 * @return type of data structure
 */
int CyclicLogDefTable::getKind(const int key)
{
    return m_logDefinitionTable[key].kind;
}

/**
 * Getting size of the fixed data
 * @param[in] key - target key
 * @return size of the fixed data
 */
int CyclicLogDefTable::getRecSize(const int key)
{
    return m_logDefinitionTable[key].recSize;
}

/**
 * Getting name of the log file
 * @param[in] key - target key
 * @return name of the log file
 */
std::string CyclicLogDefTable::getFileName(const int key)
{
    return m_logDefinitionTable[key].fileName;
}

/**
 * Getting extension
 * @param[in] key - target key
 * @return extension
 */
std::string CyclicLogDefTable::getExtension(const int key)
{
    return m_logDefinitionTable[key].extension;
}

/**
 * Getting file size
 * @param[in] key - target key
 * @return file size
 */
int CyclicLogDefTable::getFileSize(const int key)
{
    return m_logDefinitionTable[key].fileSize;
}

/**
 * Getting output enabled
 * @param[in] key - target key
 * @return output enabled
 */
int CyclicLogDefTable::getOutputEnabled(const int key)
{
    return m_logDefinitionTable[key].outputEnabled;
}

/**
 * Getting output level
 * @param[in] key - target key
 * @param[in] index - index
 * @return output level
 */
int CyclicLogDefTable::getOutputLevel(const int key, const int index)
{
    if(index >= LDD_LOG_LEVEL_KIND_NUM || index < 0)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value [index: %d]", __FUNCTION__, index);
        return LDD_DEFAULT_INACTIVE;
    }
    else
    {
        return m_logDefinitionTable[key].outputLevel[index];
    }
}

/**
 * Getting trigger level
 * @param[in] key - target key
 * @param[in] index - index
 * @return trigger level
 */
int CyclicLogDefTable::getTriggerLevel(const int key, const int index)
{
    if(index >= LDD_LOG_LEVEL_KIND_NUM || index < 0)
    {
        LDD_WARN_LOG("[%s] Illegal input argument value! [index: %d]", __FUNCTION__, index);
        return LDD_DEFAULT_INACTIVE;
    }
    else
    {
        return m_logDefinitionTable[key].triggerLevel[index];
    }
}

}
}
}
