/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <fstream>
#include "LogdogParamFileManager.h"
#include "logdogd.h"
#include "common/StringUtil.h"
#include "common/CommandUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogdogParamFileManager* LogdogParamFileManager::m_instance = nullptr;

/**
 * Constructor
 */
LogdogParamFileManager::LogdogParamFileManager()
{
    setDefaultParam();
}

/**
 * Destructor
 */
LogdogParamFileManager::~LogdogParamFileManager()
{
}

/**
 * Getting instance.
 * @return LogdogParamFileManager object
 */
LogdogParamFileManager& LogdogParamFileManager::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new LogdogParamFileManager();
    }

    return *m_instance;
}

int LogdogParamFileManager::readALLParamFileValue()
{
    int ret = 0;

    
    std::vector<std::string> fileList;
    CommandUtil::getFileList(LDD_PARAM_FILE_BASE_PATH, fileList);

    for (auto itr = fileList.begin(); itr != fileList.end(); ++itr)
    {
        
        const std::vector<std::string> wString = StringUtil::split(*itr, LDD_PARAM_FILE_BASE_KEY);
        if (wString.size() > 1)
        {
            
            auto result = m_paramFileVal.find(wString[0]);
            if (result != m_paramFileVal.end())
            {
                
                setParamFileValue(wString[0], wString[1]);
            }
            else
            {
                
                LDD_INFO_LOG("[%s(%d)] unknown param file[%s]", __FUNCTION__, __LINE__, itr->c_str());
            }

            LDD_DEBUG_LOG("[%s(%d)] Param File[%s]", __FUNCTION__, __LINE__, itr->c_str());
        }
    }

    return ret;
}

bool LogdogParamFileManager::readParamFileValue(const std::string key)
{
    bool ret = false;

    
    std::vector<std::string> fileList;
    CommandUtil::getFileList(LDD_PARAM_FILE_BASE_PATH, fileList);

    for (auto itr = fileList.begin(); itr != fileList.end(); ++itr)
    {
        
        const std::vector<std::string> wString = StringUtil::split(*itr, LDD_PARAM_FILE_BASE_KEY);
        if (wString.size() > 1)
        {
            if (wString[0] == key)
            {
                
                setParamFileValue(wString[0], wString[1]);
                ret = true;
                break;
            }
        }
    }

    return ret;
}

/**
 * Getting param string
 * @return param string  read value string or "UNREAD"
 */
std::string LogdogParamFileManager::getParamFileValue(const std::string key)
{
    
    if (m_paramFileVal[key] == LDD_PARAM_FILE_DEFAULT_PARAM)
    {
        readParamFileValue(key);
    }
    return m_paramFileVal[key];
}

/**
 * Setting param string
 */
bool LogdogParamFileManager::setParamFileValue(const std::string key, const std::string val, bool isFileUpdate)
{
    bool ret = false;

    
    if (isFileUpdate)
    {
        if (m_paramFileVal[key] == LDD_PARAM_FILE_DEFAULT_PARAM)
        {
            
            if (getParamFileValue(key) == LDD_PARAM_FILE_DEFAULT_PARAM)
            {
                
                std::string createFilePath = LDD_PARAM_FILE_BASE_PATH + "/" + key + LDD_PARAM_FILE_BASE_KEY + val;
                std::ofstream(createFilePath.c_str());
                LDD_INFO_LOG("[%s] Param File create[%s]", __FUNCTION__, createFilePath.c_str());

                
                ret = true;
            }
            
        }

        if (!ret)
        {
            
            std::string old_filename = LDD_PARAM_FILE_BASE_PATH + "/" + key + LDD_PARAM_FILE_BASE_KEY + m_paramFileVal[key];
            std::string new_filename = LDD_PARAM_FILE_BASE_PATH + "/" + key + LDD_PARAM_FILE_BASE_KEY + val;
            if (std::rename(old_filename.c_str(), new_filename.c_str()))
            {
                LDD_ERROR_LOG("[%s] rename err old[%s] new[%s]", __FUNCTION__, old_filename.c_str(), new_filename.c_str());
            }
            else
            {
                
                ret = true;
                LDD_INFO_LOG("[%s] Param File Update old[%s] new[%s]", __FUNCTION__, old_filename.c_str(), new_filename.c_str());
            }
        }
    }
    else
    {
        ret = true;
    }

    
    m_paramFileVal[key] = val;

    return ret;
}

/**
 * Setting default parameter
 */
void LogdogParamFileManager::setDefaultParam()
{
    
    m_paramFileVal.insert(std::make_pair(LDD_PARAM_FILE_LOGDOG_SERIAL_NUMBER_KEY, LDD_PARAM_FILE_DEFAULT_PARAM));
    m_paramFileVal.insert(std::make_pair(LDD_PARAM_FILE_LOGDOG_EVENTLOG_NUMBER_KEY, LDD_PARAM_FILE_DEFAULT_PARAM));
    m_paramFileVal.insert(std::make_pair(LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY, LDD_PARAM_FILE_DEFAULT_PARAM));

    for (auto itr = m_paramFileVal.begin(); itr != m_paramFileVal.end(); ++itr)
    {
        LDD_DEBUG_LOG("[%s] Logdog param.[%s:%s]", __FUNCTION__, itr->first.c_str(), itr->second.c_str());
    }
}


}
}
}
