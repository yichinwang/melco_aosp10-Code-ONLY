/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "tpapploggerd"

#include "tpapplogger.h"
#include "common/CyclicLogWrite.h"
#include "TPAppLoggerThread.h"
#include "TPAppLoggerManager.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

/**
 * Constructor
 */
TPAppLoggerThread::TPAppLoggerThread()
 : ThreadBase(),
   m_running(false)
{
    setSleepTime(0);
    m_usbPath.clear();
}

/**
 * Destructor
 */
TPAppLoggerThread::~TPAppLoggerThread()
{
}

/**
 * Initialization function
 *
 * @return void
 */
void TPAppLoggerThread::initialize()
{
}

/**
 * Setting input information
 *
 * @param[in] usbPath - output destination path
 * @return void
 */
void TPAppLoggerThread::setCollectLogInfo(const std::string usbPath)
{
    m_usbPath = usbPath;
}

/**
 * Thread processing function
 *
 * @return void
 */
void TPAppLoggerThread::threadProc()
{
    static bool isStartup = false;

    TLD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    // Set collection log running
    m_running = true;

    if (isStartup || !m_usbPath.empty())
    {
        TLD_INFO_LOG("[%s(%d)] Execute collection log start. [%s]", __FUNCTION__, __LINE__, m_usbPath.c_str());
        CyclicLogWrite::LogOutI(LOGID_EXECUTE_COLLECTION_LOG_START, {m_usbPath}, {128});

        // Execut collection log
        TPAppLoggerManager::getInstance()->executeCollectLog(m_usbPath);

        m_usbPath.clear();
    }
    else
    {
        // Execution support immediately after thread startup
        isStartup = true;
    }

    // Set collection log not running
    m_running = false;

    TLD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
