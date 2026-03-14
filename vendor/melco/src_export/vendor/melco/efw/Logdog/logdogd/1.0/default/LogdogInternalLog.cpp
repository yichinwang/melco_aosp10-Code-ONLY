/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "CoverityUtil.h"
#include "LogdogInternalLog.h"

#include <stdarg.h>
#include <string.h>
#include <sys/types.h>
#include <sys/syscall.h>
#include <unistd.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


std::mutex LogdogInternalLog::mtx_logBuff;
std::string LogdogInternalLog::m_logBuff = "";
bool LogdogInternalLog::m_logdogEnabled = true;

#define LOGBUFF_SIZE_MAX (102400U)

// coverity[cert_dcl50_cpp_violation]
// coverity[misra_cpp_2008_rule_8_4_1_violation]
void LogdogInternalLog::logdog_log_print(const android_LogPriority prio, const char* fmt, ...)
{
    if (m_logdogEnabled)
    {
        int res;

        struct timespec tp;
        clock_gettime(CLOCK_MONOTONIC_RAW, &tp);

        
        struct timespec ts;
        clock_gettime(CLOCK_REALTIME, &ts);
        struct tm time;
        localtime_r(&ts.tv_sec, &time);

        
        char buf[1024];
        memset(buf, 0, sizeof(buf));
        const int monthNumber = coverity::summInt_s(time.tm_mon, 1);
        res = std::snprintf(buf, sizeof(buf), "[%5ld.%06ld] %02d-%02d %02d:%02d:%02d.%09ld ",
            tp.tv_sec, tp.tv_nsec / 1000,
            monthNumber, time.tm_mday,
            time.tm_hour, time.tm_min,
            time.tm_sec, ts.tv_nsec);
        if (res < 0) {
            return;
        }

        std::string strTime = std::string(buf);

        pid_t threadId = syscall(SYS_gettid);
        (void)snprintf(buf, sizeof(buf), "%5d ", threadId);
        std::string strID = std::string(buf);

        std::string strPrio = "";
        switch (prio)
        {
            case ANDROID_LOG_FATAL:   strPrio = "F "; break;
            case ANDROID_LOG_ERROR:   strPrio = "E "; break;
            case ANDROID_LOG_WARN:    strPrio = "W "; break;
            case ANDROID_LOG_INFO:    strPrio = "I "; break;
            case ANDROID_LOG_DEBUG:   strPrio = "D "; break;
            case ANDROID_LOG_VERBOSE: strPrio = "V "; break;
            default:                                 break;
        }

        
        memset(buf, 0, sizeof(buf)); 
        va_list ap;
        va_start(ap, fmt);
        res = std::vsnprintf(buf, sizeof(buf), fmt, ap);
        va_end(ap);
        if (res < 0) {
            return;
        }

        std::string strFmt = std::string(buf);

        
        std::string strLog = strTime + strID + strPrio + strFmt + "\n";

        
        std::lock_guard<std::mutex> lk(mtx_logBuff);

        const std::string::size_type commonSize =
            coverity::summStringSizeType_s(m_logBuff.size(), strLog.size());
        if (commonSize <= LOGBUFF_SIZE_MAX) {
            m_logBuff += strLog;
        } else {
            ALOGW("There is not enough free space in the internal log buffer. New log message lost!!!");
        }
    }
}

bool LogdogInternalLog::is_logdog_log_string()
{
    return (m_logBuff.length() > 0);
}

void LogdogInternalLog::get_logdog_log_string(std::string &str)
{
    
    std::lock_guard<std::mutex> lk(mtx_logBuff);

    str = m_logBuff;
    
    m_logBuff = "";
}

}
}
}
