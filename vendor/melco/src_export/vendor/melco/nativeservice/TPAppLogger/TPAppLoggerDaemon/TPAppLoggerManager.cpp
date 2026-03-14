/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include "tpapplogger.h"
#include "common/SerialLogWrite.h"
#include "common/CyclicLogWrite.h"
#include "TPAppLoggerManager.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

/**
 * Getting instance
 *
 * @return TPAppLoggerManager instance
 */
__attribute__((noinline)) TPAppLoggerManager* TPAppLoggerManager::getInstance()
{
    static TPAppLoggerManager sInstance;
    return &sInstance;
}

/**
 * Constructor
 */
TPAppLoggerManager::TPAppLoggerManager()
    : m_suspended(false),
      m_tpAppLoggerThread(nullptr),
      m_checkInsertUsbThread(nullptr)
{
}

/**
 * Destructor
 */
TPAppLoggerManager::~TPAppLoggerManager()
{
}

/**
 * Initialization function
 *
 * @return true: success, false: failure
 */
bool TPAppLoggerManager::initialize()
{
    bool ret = false;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    // SAM function controller initialization
    ret = SamFunctionController::getInstance().initialize();

    if (ret)
    {
        // Create and initialize TPApp Logger thread
        m_tpAppLoggerThread = new (std::nothrow) TPAppLoggerThread();
        if (m_tpAppLoggerThread != nullptr) {
            m_tpAppLoggerThread->initialize();
            m_tpAppLoggerThread->threadStart();

            TLD_INFO_LOG("[%s(%d)] TPApp Logger Thread Start.", __FUNCTION__, __LINE__);
            CyclicLogWrite::LogOutI(LOGID_THREAD_TPAPPLOGGER_START);
        }

        // USB detection thread
        m_checkInsertUsbThread = new (std::nothrow) CheckInsertUsbThread();
        if (m_checkInsertUsbThread != nullptr) {
            NotifyCollectRequest_t funcBinder = nullptr;
            try {
                // coverity[cert_err59_cpp_violation:SUPPRESS]
                // coverity[misra_c_2012_rule_17_7_violation:SUPPRESS]
                funcBinder = std::bind(
                    &TPAppLoggerManager::notifyCollectRequest, this, std::placeholders::_1);
            } catch (const std::length_error& ex) {
                (void)ex;
                TLD_WARN_LOG("[%s] USB Insert thread init failed: %s.",
                    __FUNCTION__, ex.what().c_str());
                ret = false;
            }
            if ((funcBinder != nullptr) &&
                 (m_checkInsertUsbThread->addNotifyCollectRequestCallback(funcBinder) == true)) {
                m_checkInsertUsbThread->initialize();
                m_checkInsertUsbThread->threadStart();

                TLD_INFO_LOG("[%s(%d)] Check Insert USB Thread Start.", __FUNCTION__, __LINE__);
                CyclicLogWrite::LogOutI(LOGID_THREAD_CHECKINSERTUSB_START);
            }
        }
    }

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

/**
 * Terminate function
 *
 * @return void
 */
void TPAppLoggerManager::terminate()
{
    TLD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    // End thread
    terminateThread();

    // SAM function controller terminate
    SamFunctionController::getInstance().terminate();

    TLD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

/**
 * Terminate thread function
 *
 * @return void
 */
void TPAppLoggerManager::terminateThread()
{
    // Terminate USB detection thread
    if (m_checkInsertUsbThread != nullptr)
    {
        m_checkInsertUsbThread->threadAbort();
        delete m_checkInsertUsbThread;
        m_checkInsertUsbThread = nullptr;
    }

    // Terminate TPApp Logger thread
    if (m_tpAppLoggerThread != nullptr)
    {
        m_tpAppLoggerThread->threadAbort();
        delete m_tpAppLoggerThread;
        m_tpAppLoggerThread = nullptr;
    }
}

/**
 * Request collection log
 *
 * @param[in] usbPath - output destination path
 * @return request result
 */
int TPAppLoggerManager::requestCollectLog(const std::string& usbPath)
{
    int result;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(cl_mtx);

    TLD_INFO_LOG("[%s(%d)] Request collect log. [output path:%s]", __FUNCTION__, __LINE__, usbPath.c_str());
    CyclicLogWrite::LogOutI(LOGID_REQUEST_COLLECTION_LOG_START, {usbPath}, {128});

    // Collection log request check
    result = checkCollectLogReq(usbPath);

    if (result == TLD_RESULT_SUCCESS)
    {
        result = notifyCollectLogExecute(usbPath);
    }

    TLD_INFO_LOG("[%s(%d)] Request collect log result: %d", __FUNCTION__, __LINE__, result);
    CyclicLogWrite::LogOutI(LOGID_REQUEST_COLLECTION_LOG_END, {result});

    TLD_DEBUG_LOG("[%s(%d)] end[%d].", __FUNCTION__, __LINE__, result);

    return result;
}

/**
 * Collection log request check
 *
 * @param[in] usbPath - output destination path
 * @return request result
 */
int TPAppLoggerManager::checkCollectLogReq(const std::string usbPath)
{
    int result = TLD_RESULT_SUCCESS;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    TLD_INFO_LOG("[%s(%d)] Suspended:%d.", __FUNCTION__, __LINE__, m_suspended);

    // No collect during suspend
    if (m_suspended == true)
    {
        TLD_WARN_LOG("[%s(%d)] During Suspended!", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_REQUEST_CHECK_SUSPENDED);
        return TLD_RESULT_ERR_DURING_SUSPENDED;
    }

    // No collect if SAM is disabled
    if (!SamFunctionController::getInstance().isSamFunction())
    {
        TLD_WARN_LOG("[%s(%d)] SAM is disabled", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_REQUEST_CHECK_SAM_DISABLED);
        return TLD_RESULT_ERR_OTHER_REASON;
    }

    if (usbPath.empty())
    {
        TLD_WARN_LOG("[%s(%d)] Request USB path empty!", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_REQUEST_CHECK_NO_EXTERNAL_DEVICE);
        return TLD_RESULT_ERR_NOT_INSERTED;
    }

    TLD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, result);

    return result;
}

/**
 * Notify collection log execution
 *
 * @param[in] usbPath - output destination path
 * @return notify result
 */
int TPAppLoggerManager::notifyCollectLogExecute(const std::string& usbPath)
{
    
    int result = TLD_RESULT_SUCCESS;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    if ((m_tpAppLoggerThread != nullptr) && (!m_tpAppLoggerThread->isRunning()))
    {
        TLD_INFO_LOG("[%s(%d)] TPApp Logger thread execute.", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutI(LOGID_EXECUTE_TPAPPLOGGER_THREAD_WAKEUP);

        // Setting input information
        m_tpAppLoggerThread->setCollectLogInfo(usbPath);

        // Notify collection log execution
        m_tpAppLoggerThread->notifyCollectLogExecute();
    }
    else
    {
        // Skip collection log execution
        TLD_WARN_LOG("[%s(%d)] Skip collection log.", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_EXECUTE_TPAPPLOGGER_THREAD_BUSY);

        result = TLD_RESULT_ERR_BUSY;
    }

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    
    return result;
}

/**
 * Execute collection log
 *
 * @param[in] usbPath - output destination path
 * @return void
 */
void TPAppLoggerManager::executeCollectLog(const std::string& usbPath)
{
    int msgRes = TLD_RESULT_SUCCESS;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    TLD_INFO_LOG("[%s(%d)] Execute collection log.", __FUNCTION__, __LINE__);
    CyclicLogWrite::LogOutI(LOGID_EXECUTE_COLLECTION_LOG);

    // Check output destination path
    struct stat s;
    int ret_stat = stat(usbPath.c_str(), &s);
    if (ret_stat == 0)
    {
        // Execute collection log
        bool result = SamFunctionController::getInstance().exportCollectLog(usbPath);

        if (result == false)
        {
            TLD_WARN_LOG("[%s(%d)] Export collection log to external memory failed!", __FUNCTION__, __LINE__);
            CyclicLogWrite::LogOutW(LOGID_EXECUTE_COLLECTION_LOG_ERROR);
            msgRes = TLD_RESULT_ERR_OTHER_REASON;
        }
    }
    else
    {
        TLD_WARN_LOG("[%s(%d)] No external memory!", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutW(LOGID_EXECUTE_COLLECTION_LOG_ERROR_NO_DEVICE);
        msgRes = TLD_RESULT_ERR_NOT_INSERTED;
    }

    // Output result to Logdog Serial log
    SerialLogWrite::outputTPAppLoggerResult(msgRes);

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

/**
 * Notify suspend
 *
 * @return void
 */
void TPAppLoggerManager::notifyCollectLogSuspend()
{
    std::lock_guard<std::mutex> lock(cl_mtx);

    m_suspended = true;
    TLD_INFO_LOG("[%s(%d)] Change suspended flag enable.", __FUNCTION__, __LINE__);
    CyclicLogWrite::LogOutI(LOGID_REQUEST_SET_SUSPENDED, {m_suspended});
}

/**
 * Notify resume
 *
 * @return void
 */
void TPAppLoggerManager::notifyCollectLogResume()
{
    std::lock_guard<std::mutex> lock(cl_mtx);

    m_suspended = false;
    TLD_INFO_LOG("[%s(%d)] Change suspended flag disable.", __FUNCTION__, __LINE__);
    CyclicLogWrite::LogOutI(LOGID_REQUEST_SET_SUSPENDED, {m_suspended});
}

/**
 * Request collection log for callback
 *
 * @param[in] usbPath - output destination path
 * @return void
 */
void TPAppLoggerManager::notifyCollectRequest(const std::string& usbPath)
{
    // Request collection log
    int result = requestCollectLog(usbPath);

    if (result != TLD_RESULT_SUCCESS)
    {
        // Output result to Logdog Serial log
        SerialLogWrite::outputTPAppLoggerResult(result);
    }
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
