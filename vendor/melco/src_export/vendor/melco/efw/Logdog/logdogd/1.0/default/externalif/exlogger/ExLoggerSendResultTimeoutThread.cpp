/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "ExLoggerSendResultTimeoutThread.h"
#include "logdogd.h"
#include "LogdogExLoggerDeclaration.h"

#include <sys/file.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

static const int LOGDOG_EXLOGGER_SENDRESULT_CHECK_MSEC = 100;

ExLoggerSendResultTimeoutThread::ExLoggerSendResultTimeoutThread(int msec)
 : TimeoutThreadBase("exlog:SndRsTout", msec),
   m_joinDone(false),
   m_complete(false),
   m_sendResult(LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_NONE)
{
    setSleepTime(LOGDOG_EXLOGGER_SENDRESULT_CHECK_MSEC);
}

void ExLoggerSendResultTimeoutThread::threadProc()
{
    while(1)
    {
        if (m_complete || isAbort())
        {
            LDD_DEBUG_LOG("[%s(%d)] ExLoggerSendResultTimeoutThread: break!", __FUNCTION__, __LINE__);
            break;
        }
        usleep(sleepTime);
    }
}

void ExLoggerSendResultTimeoutThread::notifyComplete()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    m_complete = true;
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void ExLoggerSendResultTimeoutThread::setSendResult(uint8_t val)
{
    if (m_sendResult == LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_NONE)
    {
        
        m_sendResult = val;
    }
}

void ExLoggerSendResultTimeoutThread::threadJoin()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    m_joinDone = true;
    TimeoutThreadBase::threadJoin();
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

}
}
}
