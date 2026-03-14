/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "CollectInfoRequestThread.h"
#include "logdogd.h"

#include <sys/file.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

static const int LDD_COLLECTINFO_TIMEOUT_MSEC = 20 * 1000; 
static const int LDD_COLLECTINFO_CHECK_MSEC = 100; 


CollectInfoRequestThread::CollectInfoRequestThread(int outputKind, LDD_COLLECTINFO_REQUEST_KIND requestKind)
 : TimeoutThreadBase("collectinforqst", LDD_COLLECTINFO_TIMEOUT_MSEC),
   m_joinDone(false),
   m_complete(false),
   m_outputKind(outputKind),
   m_requestKind(requestKind)
{
    setSleepTime(LDD_COLLECTINFO_CHECK_MSEC); 

}

void CollectInfoRequestThread::threadProc()
{
    while(1)
    {
        if (m_complete || isAbort())
        {
            
            LDD_INFO_LOG("[%s(%d)] CollectInfoRequestThread break!", __FUNCTION__, __LINE__);
            break;
        }

        usleep(sleepTime);
    }
}
void CollectInfoRequestThread::notifyComplete()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    m_complete = true;
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void CollectInfoRequestThread::threadJoin()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    m_joinDone = true;
    TimeoutThreadBase::threadJoin();
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}


}
}
}
