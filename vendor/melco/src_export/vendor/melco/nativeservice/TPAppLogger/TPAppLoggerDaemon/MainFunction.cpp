/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include "tpapplogger.h"
#include "common/CyclicLogWrite.h"
#include "MainFunction.h"
#include "TPAppLoggerManager.h"
#include "SamFunctionController.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

std::mutex MainFunction::que_mtx;

/**
 * Getting Singleton Instance
 *
 * @return MainFunction object
 */
__attribute__((noinline)) MainFunction* MainFunction::getInstance()
{
    static MainFunction sInstance;
    return &sInstance;
}

/**
 * Constructor
 */
MainFunction::MainFunction()
 : m_mainFunctionStatus(TLD_STATUS_NON_OPERATION)
{
}

/**
 * Destructor
 */
MainFunction::~MainFunction()
{
}

/**
 * Initializing the main function
 *
 * @return 0: success, -1: failure
 */
int MainFunction::initialize()
{
    int result = -1;

    TLD_INFO_LOG("[MainFunction::%s] start.", __FUNCTION__);
    CyclicLogWrite::LogOutI(LOGID_DAEMON_INITIALIZE);

    setMainFunctionStatus(TLD_STATUS_APP_INITIALIZING);

    // initialize call
    bool ret = TPAppLoggerManager::getInstance()->initialize();

    if (ret)
    {
        setMainFunctionStatus(TLD_STATUS_NORMAL_OPERATION);
        result = 0;
    }

    TLD_INFO_LOG("[MainFunction::%s] end.", __FUNCTION__);

    return result;
}

/**
 * Running the main function
 *
 * @return void
 */
void MainFunction::exec()
{
    // Called at periodic
    static unsigned int count = 0;
    count++;

    // Execute state transition if there is a state change notification
    if (isNextStatQueue())
    {
        std::lock_guard<std::mutex> lock(que_mtx);
        TLD_INFO_LOG("[MainFunction::%s] Stat queuing data size[%d].", __FUNCTION__, static_cast<int>(m_nextStatQue.size()));

        TLD_STATUS nextStat = m_nextStatQue.front();

        TLD_INFO_LOG("[MainFunction::%s] Next queued status[%d].", __FUNCTION__, nextStat);
        CyclicLogWrite::LogOutI(LOGID_MAIN_NEXT_QUEUED_STATUS, {nextStat});

        setMainFunctionStatus(nextStat);
        m_nextStatQue.pop_front();
    }

    TLD_DEBUG_LOG("[MainFunction::%s] start state[%d] count[%u].", __FUNCTION__, m_mainFunctionStatus, count);

    switch (m_mainFunctionStatus)
    {
        case TLD_STATUS_NON_OPERATION:
        case TLD_STATUS_APP_INITIALIZING:
        case TLD_STATUS_NORMAL_OPERATION:
//            TLD_DEBUG_LOG("[MainFunction::%s] NOP.", __FUNCTION__);
            break;
        case TLD_STATUS_APP_STOPPING:
            appStop();
            break;
        case TLD_STATUS_SUSPEND:
            suspended();
            break;
        case TLD_STATUS_APP_RESTARTING:
            appRestart();
            break;
        case TLD_STATUS_ABORT:
        default:
            // NOP
            break;
    }

    // Count reset for overflow
    if (count == 100000) count = 0;
}

/**
 * Check next status queue
 *
 * @return true : existence, false : none
 */
bool MainFunction::isNextStatQueue() const
{
    return (m_nextStatQue.empty()) ? false : true;
}

/**
 * Notify APP_STOP to Mainfunction
 *
 * @return void
 */
void MainFunction::notifyMainFunctionAppStop()
{
    TLD_DEBUG_LOG("[MainFunction::%s] start.", __FUNCTION__);

    std::lock_guard<std::mutex> lock(que_mtx);

    m_nextStatQue.push_back(TLD_STATUS_APP_STOPPING);
    TLD_DEBUG_LOG("[MainFunction::%s] Manager suspend flag:%d.", __FUNCTION__, TPAppLoggerManager::getInstance()->isSuspended());
}

/**
 * Notify APP_RESTART to Mainfunction
 *
 * @return void
 */
void MainFunction::notifyMainFunctionRestart()
{
    TLD_DEBUG_LOG("[MainFunction::%s] start.", __FUNCTION__);

    std::lock_guard<std::mutex> lock(que_mtx);

    m_nextStatQue.push_back(TLD_STATUS_APP_RESTARTING);
    TLD_DEBUG_LOG("[MainFunction::%s] Manager suspend flag:%d.", __FUNCTION__, TPAppLoggerManager::getInstance()->isSuspended());
}

/**
 * Setting Mainfunction status
 *
 * @param[in] stat - next status
 * @return void
 */
void MainFunction::setMainFunctionStatus(const TLD_STATUS stat)
{
    TLD_DEBUG_LOG("[MainFunction::%s] start.", __FUNCTION__);

    TLD_STATUS prevStat;
    prevStat = m_mainFunctionStatus;

    switch (stat)
    {
        case TLD_STATUS_NON_OPERATION:
            // NOP
            break;
        case TLD_STATUS_APP_INITIALIZING:
            switch (m_mainFunctionStatus)
            {
                case TLD_STATUS_NON_OPERATION:
                    m_mainFunctionStatus = TLD_STATUS_APP_INITIALIZING;
                    break;
                default:
                    // NOP
                    break;
            }
            break;

        case TLD_STATUS_NORMAL_OPERATION:
            switch (m_mainFunctionStatus)
            {
                case TLD_STATUS_APP_INITIALIZING:
                case TLD_STATUS_APP_RESTARTING:
                    m_mainFunctionStatus = TLD_STATUS_NORMAL_OPERATION;
                    break;
                default:
                    // NOP
                    break;
            }
            break;

        case TLD_STATUS_APP_RESTARTING:
            switch (m_mainFunctionStatus)
            {
                case TLD_STATUS_APP_STOPPING:
                case TLD_STATUS_SUSPEND:
                    m_mainFunctionStatus = TLD_STATUS_APP_RESTARTING;
                    break;
                default:
                    // NOP
                    break;
            }
            break;

        case TLD_STATUS_APP_STOPPING:
            switch (m_mainFunctionStatus)
            {
                case TLD_STATUS_APP_INITIALIZING:
                case TLD_STATUS_NORMAL_OPERATION:
                case TLD_STATUS_APP_RESTARTING:
                    m_mainFunctionStatus = TLD_STATUS_APP_STOPPING;
                    // NOP
                    break;
                default:
                    // NOP
                    break;
            }
            break;

        case TLD_STATUS_SUSPEND:
            switch (m_mainFunctionStatus)
            {
                case TLD_STATUS_APP_STOPPING:
                    m_mainFunctionStatus = TLD_STATUS_SUSPEND;
                    // NOP
                    break;
                default:
                    // NOP
                    break;
            }
            break;

        case TLD_STATUS_ABORT:
        default:
            // NOP
            break;
    }

    TLD_INFO_LOG("[MainFunction::%s] setStat[%d] prevStat[%d] -> nextStat[%d]", __FUNCTION__, stat, prevStat, m_mainFunctionStatus);
    CyclicLogWrite::LogOutI(LOGID_MAIN_CHANGE_STATUS, {stat, prevStat, m_mainFunctionStatus});
}

/**
 * Suspended function
 *
 * @return void
 */
void MainFunction::suspended()
{
    TLD_DEBUG_LOG("[MainFunction::%s] start.", __FUNCTION__);

#ifdef TLD_SAM_ON
    // When SAM is enabled, library unload call
    if (SamFunctionController::getInstance().isSamFunction())
    {
        TLD_INFO_LOG("[MainFunction::%s] Unload Export library for state mismatch.", __FUNCTION__);
        CyclicLogWrite::LogOutI(LOGID_LIBRARY_UNLOAD_STATUS_MISMATCH);

        // Library unload for state mismatch
        std::vector<int> samFunction;
        SamFunctionController::getInstance().exportLogEnable(samFunction);
    }
#endif

    TLD_DEBUG_LOG("[MainFunction::%s] end.", __FUNCTION__);
}

/**
 * Stopping function
 *
 * @return void
 */
void MainFunction::appStop()
{
    TLD_INFO_LOG("[MainFunction::%s] start.", __FUNCTION__);
    CyclicLogWrite::LogOutI(LOGID_APPSTOP_START);

    // notify suspend
    TPAppLoggerManager::getInstance()->notifyCollectLogSuspend();
    TLD_INFO_LOG("[MainFunction::%s] Manager suspend flag:%d.", __FUNCTION__, TPAppLoggerManager::getInstance()->isSuspended());

#ifdef TLD_SAM_ON
    TLD_STATUS lastStat = TLD_STATUS_NON_OPERATION;

    // Check latest status change notification
    if (isNextStatQueue())
    {
        std::lock_guard<std::mutex> lock(que_mtx);
        lastStat = m_nextStatQue.back();
        TLD_INFO_LOG("[MainFunction::%s] Latest stat[%d].", __FUNCTION__, lastStat);
    }

    // Unload library only when APP_RESTART/APP_RESUME is not received
    if (lastStat != TLD_STATUS_APP_RESTARTING)
    {
        TLD_INFO_LOG("[MainFunction::%s] Unload Export library by receiving APP_STOP.", __FUNCTION__);
        CyclicLogWrite::LogOutI(LOGID_LIBRARY_UNLOAD_RECV_APPSTOP);

        // Library unload
        std::vector<int> samFunction;
        SamFunctionController::getInstance().exportLogEnable(samFunction);
    }
    else
    {
        TLD_INFO_LOG("[MainFunction::%s] Do not unload Export library.", __FUNCTION__);
        CyclicLogWrite::LogOutI(LOGID_LIBRARY_NO_UNLOAD);
    }
#endif

    setMainFunctionStatus(TLD_STATUS_SUSPEND);

    TLD_INFO_LOG("[MainFunction::%s] end.", __FUNCTION__);
    CyclicLogWrite::LogOutI(LOGID_APPSTOP_END);
}

/**
 * Restarting function
 *
 * @return void
 */
void MainFunction::appRestart()
{
    TLD_INFO_LOG("[MainFunction::%s] start.", __FUNCTION__);
    CyclicLogWrite::LogOutI(LOGID_APPRESTART_START);

    // notify resume
    TPAppLoggerManager::getInstance()->notifyCollectLogResume();
    TLD_INFO_LOG("[MainFunction::%s] Manager suspend flag:%d.", __FUNCTION__, TPAppLoggerManager::getInstance()->isSuspended());

    setMainFunctionStatus(TLD_STATUS_NORMAL_OPERATION);

    TLD_INFO_LOG("[MainFunction::%s] end.", __FUNCTION__);
    CyclicLogWrite::LogOutI(LOGID_APPRESTART_END);
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
