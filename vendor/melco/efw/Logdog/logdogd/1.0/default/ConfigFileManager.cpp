/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "ConfigFileManager.h"
#include "logdogd.h"
#include "logdogdDefine.h"
#include "SerialLogDefTable.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

ConfigFileManager* ConfigFileManager::m_instance = nullptr;

/**
 * Constructor
 */
ConfigFileManager::ConfigFileManager()
{
}

/**
 * Destructor
 */
ConfigFileManager::~ConfigFileManager()
{
}

/**
 * Getting instance.
 * @return ConfigFileManager object
 */
ConfigFileManager& ConfigFileManager::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new ConfigFileManager();
    }

    return *m_instance;
}

/**
 * Reading LogdogConfig
 * @return 0: success, -1: failure
 */
int ConfigFileManager::readLogdogConfig()
{
    return m_logdogConfig.read();
}

/**
 * Reading CyclicLogDefTable
 * @return 0: success, -1: failure
 */
int ConfigFileManager::readCyclicLogDefTable()
{
    return m_cyclicLogDefTable.read();
}

/**
 * Reading SerialLogDefTable
 * @return 0: success, -1: failure
 */
int ConfigFileManager::readSerialLogDefTable()
{
    return m_serialLogDefTable.read();
}

/**
 * Setting devices
 * @return 0: success, -1: failure
 */
int ConfigFileManager::setDeviceConfig()
{
    if(m_cyclicLogDefTable.isEmpty())
    {
        LDD_FATAL_LOG("[%s] config table empty.", __FUNCTION__);
        return -1;
    }

    /* opening config */
    LDD_INFO_LOG("[%s] open %s", __FUNCTION__, MLD_CONFIG_FILE);
    int cnt = 0;
    int fd = -1;
    static const int LDD_OPEN_RETRY_MAX = 5;
    while (1)
    {
        fd = open(MLD_CONFIG_FILE, O_WRONLY | O_DSYNC);
        if (fd == -1)
        {
            LDD_ERROR_LOG("[%s] MLD_CONFIG_FILE open fail. (errno=%d)", __FUNCTION__, errno);

            // Retrying LDD_OPEN_RETRY_MAX times on error
            if (cnt >= LDD_OPEN_RETRY_MAX)
            {
                LDD_FATAL_LOG("[%s] MLD_CONFIG_FILE open error.", __FUNCTION__);
                return -1;
            }
            sleep(5);
            cnt++;
        }
        else
        {
            break;
        }
    }

    /* making config */
    struct mld_configuration config;
    config.pid = getpid();
    int record_num = m_cyclicLogDefTable.getRecordSize();
    config.num = record_num + m_serialLogDefTable.getRecordSize();
    LDD_DEBUG_LOG("[%s] pid:%d", __FUNCTION__, config.pid);
    LDD_DEBUG_LOG("[%s] num:%d", __FUNCTION__, config.num);

    config.list = new struct mld_log_definition[config.num];
    memset((struct mld_log_definition*)config.list, 0, sizeof(struct mld_log_definition) * config.num);
    int result = getConfigList(record_num, config.list);
    if (result != 0)
    {
        LDD_ERROR_LOG("[%s] getConfigList ret:%d", __FUNCTION__, result);
    }

    result = addSerialConfigList(config.num, config.list);
    if (result != 0)
    {
        LDD_ERROR_LOG("[%s] addSerialConfigList ret:%d", __FUNCTION__, result);
    }

    result = ioctl(fd, MLD_SET_CONFIG, &config);
    if (result != 0)
    {
        LDD_ERROR_LOG("[%s] ioctl MLD_SET_CONFIG ret:%d", __FUNCTION__, result);
    }

    close(fd);
    LDD_INFO_LOG("[%s] close.", __FUNCTION__);

    delete[] config.list;
    return 0;
}

/**
 * Getting cyclicLogDefTable.
 * @return CyclicLogDefTable object
 */
CyclicLogDefTable* ConfigFileManager::getCyclicLogDefTable()
{
    return &m_cyclicLogDefTable;
}

/**
 * Getting serialLogDefTable.
 * @return SerialLogDefTable object
 */
SerialLogDefTable* ConfigFileManager::getSerialLogDefTable()
{
    return &m_serialLogDefTable;
}

/**
 * Getting logdogConfig.
 * @return LogdogConfig object
 */
LogdogConfig* ConfigFileManager::getLogdogConfig()
{
    return &m_logdogConfig;
}

/**
 * Getting configuration list
 * @return 0: success, -1: failure
 */
int ConfigFileManager::getConfigList(const int configNum, struct mld_log_definition* configList)
{
    if (configList == nullptr)
    {
        LDD_ERROR_LOG("[%s] argument illegal", __FUNCTION__);
        return -1;
    }

    for (int i = 0; i < configNum; i++)
    {
        struct mld_log_definition configData;

        int function_type = 0;
        int result = m_cyclicLogDefTable.getFuncID(i, &function_type);
        if (result == 0)
        {
            configData.id = function_type;
        }
        else
        {
            LDD_ERROR_LOG("[%s] failed to get functionID", __FUNCTION__);
            return -1;
        }
        std::string name = m_cyclicLogDefTable.getName(configData.id);
        if (name.size() < MLD_FILENAME_MAX)
        {
            std::char_traits<char>::copy(configData.filename, name.c_str(), name.size()+1);
        }
        else
        {
            std::char_traits<char>::copy(configData.filename, name.c_str(), MLD_FILENAME_MAX);
            configData.filename[MLD_FILENAME_MAX-1] = '\0';
        }
        configData.data_type = m_cyclicLogDefTable.getKind(configData.id);
        configData.fixed_data_size = m_cyclicLogDefTable.getRecSize(configData.id);
        configData.buff_size = m_cyclicLogDefTable.getBufSize(configData.id);
        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            configData.level_output[j] = m_cyclicLogDefTable.getOutputLevel(configData.id, j);
            configData.backup_enabled[j] = m_cyclicLogDefTable.getTriggerLevel(configData.id, j);
        }
        configData.output_enabled = m_cyclicLogDefTable.getOutputEnabled(configData.id);
        configData.is_serial = 0;

        memcpy(&configList[i], &configData, sizeof(struct mld_log_definition));

        LDD_DEBUG_LOG("[%s] list:id:%d", __FUNCTION__, configList[i].id);
        LDD_DEBUG_LOG("[%s] list:file_name:%s", __FUNCTION__, configList[i].filename);
        LDD_DEBUG_LOG("[%s] list:data_type:%d", __FUNCTION__, configList[i].data_type);
        LDD_DEBUG_LOG("[%s] list:fixed_data_size:%d", __FUNCTION__, configList[i].fixed_data_size);
        LDD_DEBUG_LOG("[%s] list:buff_size:%d", __FUNCTION__, configList[i].buff_size);
        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            LDD_DEBUG_LOG("[%s] list:level_output[%d]:%d", __FUNCTION__, j, configList[i].level_output[j]);
        }
        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            LDD_DEBUG_LOG("[%s] list:backup_enabled[%d]:%d", __FUNCTION__, j, configList[i].backup_enabled[j]);
        }
        LDD_DEBUG_LOG("[%s] list:output_enabled:%d", __FUNCTION__, configList[i].output_enabled);
    }
    return 0;
}

/**
 * Adding serial configuration list
 * @return 0: success, -1: failure
 */
int ConfigFileManager::addSerialConfigList(const int configNum, struct mld_log_definition* configList)
{
    if (configList == nullptr)
    {
        LDD_ERROR_LOG("[%s] argument illegal", __FUNCTION__);
        return -1;
    }

    struct mld_log_definition configData;
    configData.data_type = LDD_CLOG_DATA_TYPE_BINARY;
    configData.fixed_data_size = 0;

    for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
    {
        configData.backup_enabled[j] = 0;  // unused
    }
    configData.output_enabled = 1;
    configData.is_serial = 1;

    const int SERIAL_CONFIGS_NUM = m_serialLogDefTable.getRecordSize();

    for (int i = 0; i < SERIAL_CONFIGS_NUM; ++i)
    {
        int fid = 0;
        int result = m_serialLogDefTable.getFuncID(i, &fid);
        if (result == 0)
        {
            configData.id = fid;
        }
        else
        {
            LDD_ERROR_LOG("[%s] failed to get functionID", __FUNCTION__);
            return -1;
        }

        std::string name = m_serialLogDefTable.getName(fid);
        if (name.size() < MLD_FILENAME_MAX)
        {
            std::char_traits<char>::copy(configData.filename, name.c_str(), name.size()+1);
        }
        else
        {
            std::char_traits<char>::copy(configData.filename, name.c_str(), MLD_FILENAME_MAX);
            configData.filename[MLD_FILENAME_MAX-1] = '\0';
        }

        configData.buff_size = m_serialLogDefTable.getBuffSize(fid);

        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            auto logType = static_cast<LDD_LOGLEVEL_POS>(j);
            int isLevelOutputEnabledGlobally = m_logdogConfig.getSerialLevelOutput(logType);
            int isLevelOutputEnabledForConfig = m_serialLogDefTable.isLogOutputEnabled(fid, logType);
            configData.level_output[j] = isLevelOutputEnabledGlobally | isLevelOutputEnabledForConfig;
        }

        // Add to final position
        if (configNum >= (unsigned int)(SERIAL_CONFIGS_NUM + i)) {
            memcpy(&configList[(unsigned int)configNum - (unsigned int)SERIAL_CONFIGS_NUM + i], &configData, sizeof(struct mld_log_definition));
        } else {
            LDD_ERROR_LOG("[%s] negative index value for configList array", __FUNCTION__);
            continue;
        }
        LDD_DEBUG_LOG("[%s] list:id:%d", __FUNCTION__, configList[configNum - SERIAL_CONFIGS_NUM + i].id);
        LDD_DEBUG_LOG("[%s] list:file_name:%s", __FUNCTION__, configList[configNum - SERIAL_CONFIGS_NUM + i].filename);
        LDD_DEBUG_LOG("[%s] list:data_type:%d", __FUNCTION__, configList[configNum - SERIAL_CONFIGS_NUM + i].data_type);
        LDD_DEBUG_LOG("[%s] list:fixed_data_size:%d", __FUNCTION__, configList[configNum - SERIAL_CONFIGS_NUM + i].fixed_data_size);
        LDD_DEBUG_LOG("[%s] list:buff_size:%d", __FUNCTION__, configList[configNum - SERIAL_CONFIGS_NUM + i].buff_size);
        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            LDD_DEBUG_LOG("[%s] list:level_output[%d]:%d", __FUNCTION__, j, configList[configNum - SERIAL_CONFIGS_NUM + i].level_output[j]);
        }
        for (int j = 0; j < LDD_LOG_LEVEL_KIND_NUM; j++)
        {
            LDD_DEBUG_LOG("[%s] list:backup_enabled[%d]:%d", __FUNCTION__, j, configList[configNum - SERIAL_CONFIGS_NUM + i].backup_enabled[j]);
        }
        LDD_DEBUG_LOG("[%s] list:output_enabled:%d", __FUNCTION__, configList[configNum - SERIAL_CONFIGS_NUM + i].output_enabled);
    }

    return 0;
}

}
}
}
