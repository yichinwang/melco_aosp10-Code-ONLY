/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <iostream>
#include "ThreadBase.h"
#include "logdogd.h"
#include "common/CommandUtil.h"
#include <sys/prctl.h>


ThreadBase::ThreadBase(const std::string &name)
 : abort_(false),
   notify_(false),
   m_setNotifyEnable(false),
   name_(name),
   th_(nullptr)
{
    
};


ThreadBase::~ThreadBase()
{
    LDD_DEBUG_LOG("[ThreadBase] Destructor start.");

    
    threadAbort();
    threadJoin();

    LDD_DEBUG_LOG("[ThreadBase] Destructor end.");
}


void ThreadBase::threadStart() {
    {
        std::lock_guard<std::mutex> lk(mtx3_);
        if (!th_)
        {
            abort_ = false;
            std::lock_guard<std::mutex> lk2(mtx2_);
            th_ = new std::thread(&ThreadBase::run, this);
        }
    }
}


void ThreadBase::threadAbort() {
    LDD_DEBUG_LOG("[ThreadBase::%s] start.", __FUNCTION__);
    {
        std::lock_guard<std::mutex> lk(mtx3_);
        if (!abort_) {
            LDD_INFO_LOG("[%s].", __FUNCTION__);
            abort_ = true;
            cv_.notify_all();
        }
    }
    LDD_DEBUG_LOG("[ThreadBase::%s] end.", __FUNCTION__);
}


void ThreadBase::threadJoin() {
    LDD_DEBUG_LOG("[ThreadBase::%s] start.", __FUNCTION__);
    {
        std::lock_guard<std::mutex> lk(mtx2_);
        if (th_)
        {
            th_->join();
            delete th_;
            th_ = nullptr;
        }
    }
    LDD_DEBUG_LOG("[ThreadBase::%s] end.", __FUNCTION__);
}


void ThreadBase::threadRestart() {
    
    threadAbort();
    threadJoin();
    threadStart();
}

void ThreadBase::run() {
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    // set thread name
    prctl(PR_SET_NAME, name_.substr(0, 15).c_str(), nullptr, nullptr, nullptr);

    
    if (m_beforeRunSleepTime != 0) 
    {
        LDD_DEBUG_LOG("[%s] m_beforeRunSleepTime=[%d]", __FUNCTION__, m_beforeRunSleepTime);
        usleep(m_beforeRunSleepTime * 1000);
    }

    
    while (true) {
        std::unique_lock<std::mutex> lk(mtx_);

        if (abort_) {
            LDD_INFO_LOG("[%s] thread aborted !!", __FUNCTION__);
            break;
        }

        threadProc();

        
        if (sleepTime == 0)
        {
            
            
            cv_.wait(lk, [this] { return (abort_ || isNotify()); });
        }
        else
        {
            
            
            
            
            if ( isSetNotifyEnabled() )
            {
                
                wait_for(sleepTime);
            }
            else
            {
                
                
                usleep(sleepTime * 1000);
            }
        }

        notify_ = false; 
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void ThreadBase::setNotify(bool val)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    notify_ = val;
    cv_.notify_one();

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

bool ThreadBase::wait_for(int msec)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    bool ret = false;

    
    long timeoutTick = mitsubishielectric::ahu::logdogdaemon::CommandUtil::getCurrentTickLong() + msec;

    while(1)
    {
        long nowTick = mitsubishielectric::ahu::logdogdaemon::CommandUtil::getCurrentTickLong();
        if (nowTick >= timeoutTick)
        {
            
            ret = true;
            break;
        }
        else if (abort_ || isNotify())
        {
            
            break;
        }
        usleep(30 * 1000); 
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return ret;
}

