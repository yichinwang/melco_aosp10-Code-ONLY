/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"
#include "EventLog.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


std::mutex EventLog::mtx_logBuff;
std::vector<uint8_t> EventLog::m_logBuff;

void EventLog::addEventLog(const std::vector<uint8_t>& data)
{
    if (data.size() > 0)
    {
        int lognum = data[0];
        if (((0 < lognum) && (lognum <= 20)) && (((lognum * 10) + 1) == static_cast<int>(data.size())))
        {
            
            auto itr = data.begin();
            itr++; 

            
            std::lock_guard<std::mutex> lk(mtx_logBuff);
            m_logBuff.insert(m_logBuff.end(), itr, data.end());
        }
        else
        {
            
            LDD_WARN_LOG("[%s(%d)] data size error. num[%d] size[%d]", __FUNCTION__, __LINE__, data[0], static_cast<int>(data.size()));
        }
    }
}

bool EventLog::isEventLog()
{
    return (m_logBuff.size() > 0);
}

void EventLog::getEventLog(std::vector<uint8_t>& data)
{
    
    std::lock_guard<std::mutex> lk(mtx_logBuff);

    data = m_logBuff;

    
    m_logBuff.clear();
}

}
}
}
