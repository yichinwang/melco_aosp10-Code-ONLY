/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "common/CommandUtil.h"
#include "ConfigFileManager.h"
#include "LogdogConfig.h"
#include "LogdogSerialLogWriteThread.h"
#include "LogdogSerial.h"
#include "common/StringUtil.h"
#include "common/LogdogSerialLogWrite.h"
#include <sys/prctl.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

/**
 * Constructor
 */
LogdogSerialLogWriteThread::LogdogSerialLogWriteThread()
 : ThreadBase("seriallogwriter"),
   m_statusOutInterval(LDD_DEFAULT_STATUS_OUT_INTERVAL * 1000),
   m_statusOutCpuThreshold(LDD_DEFAULT_STATUS_OUT_CPU_THRESHOLD),
   m_statusOutResThreshold(LDD_DEFAULT_STATUS_OUT_RES_THRESHOLD),
   m_nextExecTime(0)
{
    LDD_DEBUG_LOG("[%s] Set Before Run Sleep Time[%d].", __FUNCTION__, LDD_LOGDOGSERIALWRITE_BEFORE_RUN_SLEEP_TIME);
    setBeforeRunSleepTime(LDD_LOGDOGSERIALWRITE_BEFORE_RUN_SLEEP_TIME); 
    LDD_DEBUG_LOG("[%s] Set Sleep Time[%d].", __FUNCTION__, LDD_LOGDOGSERIALWRITE_SLEEP_TIME);
    setSleepTime(LDD_LOGDOGSERIALWRITE_SLEEP_TIME); 
}

/**
 * Destructor
 */
LogdogSerialLogWriteThread::~LogdogSerialLogWriteThread()
{
}

void LogdogSerialLogWriteThread::initialize()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    m_statusOutInterval = ConfigFileManager::getInstance().getLogdogConfig()->getStatusOutInterval();
    
    m_statusOutCpuThreshold = ConfigFileManager::getInstance().getLogdogConfig()->getStatusOutCpuThreshold();
    
    m_statusOutResThreshold = ConfigFileManager::getInstance().getLogdogConfig()->getStatusOutResThreshold();

    if (m_statusOutInterval != 0)
    {
        
        m_statusOutInterval = m_statusOutInterval * 1000;

        
        m_nextExecTime = CommandUtil::getCurrentTickLong() + m_statusOutInterval;
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void LogdogSerialLogWriteThread::threadProc()
{
    if (m_statusOutInterval != 0)
    {
        
        long nowTime = CommandUtil::getCurrentTickLong();

        if (nowTime > m_nextExecTime)
        {
            LDD_DEBUG_LOG("[%s] Start CPU/MEM Check[%ld > %ld].", __FUNCTION__, nowTime, m_nextExecTime);

            
            std::thread threadStatusOut = std::thread([this]() {
                    prctl(PR_SET_NAME, "cpumemcheck", nullptr, nullptr, nullptr);
                    this->execStatusOut();
                });
            threadStatusOut.detach();

            
            if (nowTime > m_nextExecTime + m_statusOutInterval)
            {
                LDD_DEBUG_LOG("[%s] Correction CPU/MEM Check time[%ld -> %ld].", __FUNCTION__, m_nextExecTime, nowTime + m_statusOutInterval);
                m_nextExecTime = nowTime + m_statusOutInterval;
            }
            else
            {
                LDD_DEBUG_LOG("[%s] Update CPU/MEM Check time[%ld -> %ld].", __FUNCTION__, m_nextExecTime, m_nextExecTime + m_statusOutInterval);
                m_nextExecTime = m_nextExecTime + m_statusOutInterval;
            }
        }
    }
}


void LogdogSerialLogWriteThread::execStatusOut()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    outputTopCommand();

#if 0 
    std::vector<std::string> outputList;
    
    CommandUtil::getMemoryStatus(outputList);

    
    
    if (outputList.size() >= 6)
    {
        
        for (unsigned long i = outputList.size() - 6 ; i < outputList.size() ; ++i)
        {
            
            LDD_INFO_SERIAL_LOG("%s", outputList[i].c_str());
        }
    }

    outputList.clear();
#endif

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

}

void LogdogSerialLogWriteThread::outputTopCommand()
{
    LDD_DEBUG_LOG("[%s] Exec CPU/RES Check.", __FUNCTION__);

    std::vector<std::string> outputList;

    
    CommandUtil::getCpuStatus(outputList);

    if (outputList.size() >= LDD_LOGDOGSERIALWRITE_TOP_HEADER_ROW)
    {
        
        
        outputSummary(outputList);

        if (outputList.size() > LDD_LOGDOGSERIALWRITE_TOP_HEADER_ROW)
        {
            
            
            outputProcess(outputList);
        }
        else
        {
            LDD_WARN_LOG("[%s(%d)] Process list could not be obtained. size:%zu", __FUNCTION__, __LINE__, outputList.size());
        }
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] System status could not be obtained. size:%zu", __FUNCTION__, __LINE__, outputList.size());
    }

    LDD_DEBUG_LOG("[%s] End CPU/RES Check.", __FUNCTION__);
}

void LogdogSerialLogWriteThread::outputSummary(const std::vector<std::string> &outputList)
{
    
    
    for (int i = 0; i < LDD_LOGDOGSERIALWRITE_TOP_HEADER_ROW; i++)
    {
        
        LDD_INFO_SERIAL_LOG("%s", outputList[i].c_str());
    }
}

void LogdogSerialLogWriteThread::outputProcess(const std::vector<std::string> &outputList)
{
    
    
    std::string headerStr = outputList[LDD_LOGDOGSERIALWRITE_TOP_HEADER_ROW];
    int startIndex = LDD_LOGDOGSERIALWRITE_TOP_HEADER_ROW + 1;

    
    if (m_statusOutCpuThreshold != LDD_MAX_STATUS_OUT_CPU_THRESHOLD)
    {
        
        outputProcessForCPU(outputList, headerStr, startIndex);
    }
    if (m_statusOutResThreshold != LDD_MAX_STATUS_OUT_RES_THRESHOLD)
    {
        
        
        outputProcessForRES(outputList, headerStr, startIndex);
    }
}

void LogdogSerialLogWriteThread::outputProcessForCPU(const std::vector<std::string> &outputList, std::string &headerStr, int &startIndex)
{
    bool isAll = false;

    
    if (m_statusOutCpuThreshold == LDD_MIN_STATUS_OUT_CPU_THRESHOLD)
    {
        isAll = true;
    }

    
    std::string printStr = headerStr;
    int listSize = static_cast<int>(outputList.size());
    for (; startIndex < listSize; ++startIndex)
    {
        
        
        if (isAll || selectOutputCpuLine(outputList[startIndex]))
        {
            printStr += outputList[startIndex];
            
            LDD_INFO_SERIAL_LOG("%s", printStr.c_str());
            printStr = "";
        }
        else
        {
            
            break;
        }
    }

    if (printStr.empty())
    {
        headerStr = "";
    }

}

void LogdogSerialLogWriteThread::outputProcessForRES(const std::vector<std::string> &outputList, const std::string &headerStr, const int &startIndex)
{
    bool isAll = false;

    
    if (m_statusOutResThreshold == LDD_MIN_STATUS_OUT_RES_THRESHOLD)
    {
        isAll = true;
    }

    
    std::string printStr = headerStr;
    int listSize = static_cast<int>(outputList.size());
    int startIndex_tmp = startIndex;
    for (; startIndex_tmp < listSize; ++startIndex_tmp)
    {
        
        
        if (isAll || selectOutputResLine(outputList[startIndex_tmp]))
        {
            printStr += outputList[startIndex_tmp];
            
            LDD_INFO_SERIAL_LOG("%s", printStr.c_str());
            printStr = "";
        }
        else
        {
            
        }
    }

}

bool LogdogSerialLogWriteThread::selectOutputCpuLine(const std::string line)
{
    float val = 0;
    int retConvert = -1;
    auto columns = StringUtil::split(line, ' ', false);

    size_t index = LDD_LOGDOGSERIALWRITE_TOP_CPU_COLUMN - 1;
    if(index < columns.size())
    {
        retConvert = StringUtil::convertValueFromString(columns[index], &val);
    }
    else
    {
        LDD_ERROR_LOG("[%s] columns shortage index[%zu] str[%s]", __FUNCTION__, index, line.c_str());
    }
    return ((retConvert == 0) && (val > m_statusOutCpuThreshold));
}

bool LogdogSerialLogWriteThread::selectOutputResLine(const std::string line)
{
    float val = 0;
    int retConvert = -1;
    auto columns = StringUtil::split(line, ' ', false);

    size_t index = LDD_LOGDOGSERIALWRITE_TOP_RES_COLUMN - 1;
    if(index < columns.size())
    {
        
        if (!columns[index].empty() && columns[index].find_last_of("KMG") != std::string::npos)
        {
            std::string str_back;

            str_back = columns[index].back();
            columns[index].pop_back();
            retConvert = StringUtil::convertValueFromString(columns[index], &val);

            if (retConvert == 0)
            {
                
                if (str_back == "M")
                {
                    val = val * 1024 * 1024;
                }
                
                else if (str_back == "K")
                {
                    val = val * 1024;
                }
                
                else
                {
                    val = val * 1024 * 1024 * 1024;
                }
            }
        }
        
        else
        {
            retConvert = StringUtil::convertValueFromString(columns[index], &val);
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s] columns shortage index[%zu] str[%s]", __FUNCTION__, index, line.c_str());
    }
    return ((retConvert == 0) && (val > (m_statusOutResThreshold * 1024 * 1024)));
}

}
}
}
