/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "ResourceLogger.h"
#include "logdogd.h"
#include "LogBackupManager.h"
#include "logdogdDefine.h"
#include "common/CommandUtil.h"
#include "common/LogdogSerialLogWrite.h"
#include "cutils/properties.h"
#include <limits.h>
#include <unistd.h>

#include <iostream>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

ResourceLogger* ResourceLogger::m_instance = nullptr;

ResourceLogger* ResourceLogger::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new ResourceLogger();
    }

    return m_instance;
}

/**
 * Constructor
 */
ResourceLogger::ResourceLogger()
{
    mRunThread = false;
}

/**
 * Destructor
 */
ResourceLogger::~ResourceLogger()
{
    mRunThread = false;
}

int ResourceLogger::setprop(const std::string& propertyName,
                   const std::string& propertyValue)
{
    return property_set(propertyName.c_str(), propertyValue.c_str());
}

/**
 * Get decimal value of property.
 * @return result.
 */
int ResourceLogger::getprop(const std::string& propertyName, std::string& strValue, int& propertyValue)
{
    char cValue[PROPERTY_VALUE_MAX] = {'\0'};
    memset(cValue,0,PROPERTY_VALUE_MAX);

    int returnCode = property_get(propertyName.c_str(), cValue, nullptr);
    if (returnCode <= 0) {
        LDD_WARN_LOG("[%s(%d)] property_get failed. returnCode = %d", __FUNCTION__, __LINE__,returnCode);
        return returnCode;
    }

    unsigned int retValue = 0;
    for (int i=0;i<PROPERTY_VALUE_MAX;i++) {
        int num = (int)cValue[i];
        if (num >= '0' && num <= '9') {
            if (((INT_MAX - (num - '0')) / 10) >= retValue) {
                retValue = retValue * 10 + (num - '0');
            }
            else {
                LDD_WARN_LOG("[%s(%d)] property parsing overflow error. strValue = %s count = %d",
                        __FUNCTION__, __LINE__,cValue, i);
                return -1;
            }
        }
        else if (num == '\0') {
            break;
        }
        else if (num == ' ') {
            continue;
        }
        else {
            LDD_WARN_LOG("[%s(%d)] property data error. strValue = %s count = %d", __FUNCTION__, __LINE__,cValue, i);
            return -1;
        }
    }
    propertyValue = static_cast<int>(retValue);
    std::string sValue(cValue, strlen(cValue));
    strValue = sValue;

    return returnCode;
}

int ResourceLogger::getpid(const std::string& processName,
                           std::string& pid)
{
    std::vector<std::string> outputList;
    getPidList(processName, outputList);

    if (outputList.size() == 1) {
        std::string sValue(outputList[0].c_str(), strlen(outputList[0].c_str()));
        pid = sValue;
        return 0;
    }
    else {
        LDD_WARN_LOG("[%s(%d)] Get pid failed. size = %lu", __FUNCTION__, __LINE__, outputList.size());
        return -1;
    }    

}

/**
 * Output log file.
 * @return void
 */
void ResourceLogger::outputLogFile()
{
    usleep(100 * 1000);
    LogBackupManager::getInstance()->requestLogBackup(LDD_OUTPUT_KIND_STANDARD, LDD_EXT_KIND_SNAPSHOT,LDD_TRIGGER_TYPE_RESOURCE_LOGGER, LDD_PRIORITY_INTERNAL_HIGH, LDD_TAG_STRING_RESOURCE_LOGGER);
}

/**
 * Running the resourcelogger function.
 * @return void
 */
void ResourceLogger::exec()
{
    bool exceedThreshold = false;
    int value = 0;
    std::string pid, strValue;
    bool toRun = true;

    if (mRunThread == true) {
        toRun = false;
    } else {
        mRunThread = true;
    }

    while((mRunThread == true) && (toRun == true)) {
        setprop(PROPERTY_TRIGGER_NAME, PROPERTY_TRIGGER_OFF);
        usleep(60 * 1000 * 1000);

        getpid(SURFACEFLINGER_NAME, pid);
        setprop(PROPERTY_VALUE_NAME_SFPID, pid.c_str());
        setprop(PROPERTY_TRIGGER_NAME, PROPERTY_TRIGGER_ON);
        usleep(1 * 1000 * 1000);

        int ret = getprop(PROPERTY_VALUE_NAME_SFFD, strValue, value);
        if (ret <= 0) {
            LDD_WARN_LOG("[%s(%d)] getprop failed. ret = %d", __FUNCTION__, __LINE__, ret);
            continue;
        }

        LogdogSerialLogWrite::outputResouceLoggerNotification(strValue);

        if(THREASHOLD_UPPER <= value) {
            if(!exceedThreshold) {
                LDD_WARN_LOG("[%s(%d)] SurfaceFlinger don't have enough free fd resources. fd use = %d", __FUNCTION__, __LINE__,value);
                outputLogFile();
            }
            exceedThreshold = true;
        }
        else if (THREASHOLD_LOWER > value) {
            exceedThreshold = false;
        }
    }
}

void ResourceLogger::getPidList(
    const std::string& processName, std::vector<std::string>& outputList) const
{
    CommandUtil::getPid(processName, outputList);
}

void ResourceLogger::stopExec()
{
    mRunThread = false;
}

}
}
}
