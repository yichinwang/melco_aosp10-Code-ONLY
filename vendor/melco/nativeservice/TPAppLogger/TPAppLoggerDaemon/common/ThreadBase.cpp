/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include <iostream>

#include "tpapplogger.h"
#include "common/CommonUtil.h"
#include "common/CyclicLogWrite.h"
#include "ThreadBase.h"

using mitsubishielectric::ahu::tpapploggerd::CyclicLogWrite;

/**
 * Constructor
 */
ThreadBase::ThreadBase()
 : abort_(false),
   notify_(false),
   m_setNotifyEnable(false),
   sleepTime(30),
   m_beforeRunSleepTime(0),
   th_(nullptr)
{
    // NOP
};

/**
 * Destructor
 */
ThreadBase::~ThreadBase()
{
    TLD_DEBUG_LOG("[ThreadBase] Destructor start.");

    // Stop thread
    threadAbort();
    threadJoin();

    TLD_DEBUG_LOG("[ThreadBase] Destructor end.");
}

/**
 * Start thread
 *
 * @return void
 */
void ThreadBase::threadStart()
{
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

/**
 * Abort thread
 *
 * @return void
 */
void ThreadBase::threadAbort()
{
    TLD_DEBUG_LOG("[ThreadBase::%s] start.", __FUNCTION__);
    {
        std::lock_guard<std::mutex> lk(mtx3_);
        if (!abort_)
        {
            TLD_INFO_LOG("[%s].", __FUNCTION__);
            abort_ = true;
            cv_.notify_all();
        }
    }
    TLD_DEBUG_LOG("[ThreadBase::%s] end.", __FUNCTION__);
}

/**
 * Join thread
 *
 * @return void
 */
void ThreadBase::threadJoin()
{
    TLD_DEBUG_LOG("[ThreadBase::%s] start.", __FUNCTION__);
    {
        std::lock_guard<std::mutex> lk(mtx2_);
        if (th_)
        {
            th_->join();
            delete th_;
            th_ = nullptr;
        }
    }
    TLD_DEBUG_LOG("[ThreadBase::%s] end.", __FUNCTION__);
}

/**
 * Restart thread
 *
 * @return void
 */
void ThreadBase::threadRestart() {
    // Stop thread and then start thread
    threadAbort();
    threadJoin();
    threadStart();
}

/**
 * Thread resident processing
 *
 * @return void
 */
void ThreadBase::run() {
    TLD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    // Wait before main loop
    // When before sleep time is 0, do not call usleep
    if (m_beforeRunSleepTime != 0)
    {
        TLD_DEBUG_LOG("[%s] m_beforeRunSleepTime=[%d]", __FUNCTION__, m_beforeRunSleepTime);
        usleep(m_beforeRunSleepTime * 1000);
    }

    // Thread base main loop
    while (true)
    {
        std::unique_lock<std::mutex> lk(mtx_);

        if (abort_)
        {
            TLD_WARN_LOG("[%s] thread aborted !!", __FUNCTION__);
            CyclicLogWrite::LogOutW(mitsubishielectric::ahu::tpapploggerd::LOGID_COMMON_ABORT_THREAD);
            break;
        }

        threadProc();

        // Infinite wait (wait for Notify) if sleep Time is 0
        if (sleepTime == 0)
        {
            // Wait until the wake up condition is met
            // Wake up by call setNotify()
            cv_.wait(lk, [this] { return (abort_ || isNotify()); });
        }
        else
        {
            // Wake up by timeout
            // In the case of wait_for(), it waits until timeout at periodically (30ms)
            // In the case of usleep(), thread wakeup by setNotify() cannot be executed
            // Switch and use on a case-by-case basis
            if ( isSetNotifyEnabled() )
            {
                // cv_.wait_for() is buggy by time update, so created Self made function
                wait_for(sleepTime);
            }
            else
            {
                // Cannot wake up a thread with setNotify()
                // If setNotify() is not required, operate with m_setNotifyEnable = false.
                usleep(sleepTime * 1000);
            }
        }

        // Clear notify_
        notify_ = false;
    }

    TLD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

/**
 * Setting notification
 *
 * @param[in] val - notification value
 * @return void
 */
void ThreadBase::setNotify(const bool val)
{
    TLD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    notify_ = val;
    cv_.notify_one();

    TLD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

/**
 * Waiting process
 *
 * @param[in] msec - sleep time
 * @return true: timeout, false: wake up notification
 */
bool ThreadBase::wait_for(const int msec)
{
    TLD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    bool ret = false;

    // Get elapsed time (tick value)
    long timeoutTick = mitsubishielectric::ahu::tpapploggerd::CommonUtil::getCurrentTickLong() + msec;

    while(1)
    {
        long nowTick = mitsubishielectric::ahu::tpapploggerd::CommonUtil::getCurrentTickLong();
        if (nowTick >= timeoutTick)
        {
            // Elapsed time exceeded
            ret = true;
            break;
        }
        else if (abort_ || isNotify())
        {
            // Wake up notification
            break;
        }
        else
        {
            // Continue waiting
        }

        // 30msec wait (For monitoring Abort occurrence and Notify)
        usleep(30 * 1000);
    }

    TLD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return ret;
}

