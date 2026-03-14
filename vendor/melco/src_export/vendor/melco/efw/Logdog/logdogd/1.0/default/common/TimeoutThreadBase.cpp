/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <iostream>
#include "TimeoutThreadBase.h"
#include "logdogd.h"
#include <sys/prctl.h>


TimeoutThreadBase::TimeoutThreadBase(const std::string &name, int msec)
 : ThreadBase(name),
   m_execResult(""),
   m_timeout(msec),
   Abth_(nullptr)
{
}


TimeoutThreadBase::~TimeoutThreadBase()
{
    LDD_DEBUG_LOG("[TimeoutThreadBase] Destructor start.");

    
    threadJoin();

    if (Abth_)
    {
        LDD_INFO_LOG("TimeoutThreadBase Stop TimeoutThread.");
        Abth_->threadAbort();
        Abth_->threadJoin();
        delete Abth_;
        Abth_ = nullptr;
    }

    LDD_DEBUG_LOG("[TimeoutThreadBase] Destructor end.");
}


void TimeoutThreadBase::threadStart() {
    m_execResult = "";
    if (m_timeout>0)
    {
        Abth_ = new TimeoutAbortThread(name_ + 'X', m_timeout, std::bind(&TimeoutThreadBase::threadAbort, this));

        
        LDD_INFO_LOG("[TimeoutThreadBase::%s] Start TimeoutThread.", __FUNCTION__);
        Abth_->threadStart();
    }

    ThreadBase::threadStart();
}


void TimeoutThreadBase::threadAbort() {
    LDD_DEBUG_LOG("[TimeoutThreadBase::%s] start.", __FUNCTION__);
    if (Abth_)
    {
        
        LDD_INFO_LOG("[TimeoutThreadBase::%s] Abort TimeoutThread.", __FUNCTION__);
        if (m_execResult.empty())
        {
            if (Abth_->isTimeout())
            {
                m_execResult = LDD_THREAD_EXEC_RESULT_TIMEOUT;
            }
        }
        Abth_->threadAbort();
    }

    
    ThreadBase::threadAbort();
    if (m_execResult.empty())
    {
        m_execResult = LDD_THREAD_EXEC_RESULT_ABORT;
    }
    LDD_DEBUG_LOG("[TimeoutThreadBase::%s] end.", __FUNCTION__);
}

void TimeoutThreadBase::run() {
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    // set thread name
    prctl(PR_SET_NAME, name_.substr(0, 15).c_str(), nullptr, nullptr, nullptr);

    threadProc();

    if (m_execResult.empty())
    {
        m_execResult = LDD_THREAD_EXEC_RESULT_SUCCESS;
    }

    
    if (Abth_)
    {
        LDD_INFO_LOG("[TimeoutThreadBase::%s] Stop TimeoutThread.", __FUNCTION__);
        Abth_->threadAbort();
        Abth_->threadJoin();
        delete Abth_;
        Abth_ = nullptr;
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}
