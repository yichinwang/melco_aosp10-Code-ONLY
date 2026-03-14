/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "ExLoggerReconnectTimeoutThread.h"
#include "logdogd.h"

#include <sys/file.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

static const int LOGDOG_EXLOGGER_RECONNECT_CHECK_MSEC = 100;

ExLoggerReconnectTimeoutThread::ExLoggerReconnectTimeoutThread(int msec)
 : TimeoutThreadBase("reconnecttimeou", msec),
   m_joinDone(false),
   m_complete(false)
{
    setSleepTime(LOGDOG_EXLOGGER_RECONNECT_CHECK_MSEC);

}

void ExLoggerReconnectTimeoutThread::threadProc()
{
    while(1)
    {
        if (m_complete || isAbort())
        {

            LDD_INFO_LOG("[%s(%d)] ExLoggerReconnectTimeoutThread break!", __FUNCTION__, __LINE__);
            break;
        }

        usleep(sleepTime);
    }
}
void ExLoggerReconnectTimeoutThread::notifyComplete()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    m_complete = true;
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void ExLoggerReconnectTimeoutThread::threadJoin()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    m_joinDone = true;
    TimeoutThreadBase::threadJoin();
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}


}
}
}
