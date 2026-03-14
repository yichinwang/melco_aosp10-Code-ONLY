/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include <map>
#include <vector>

#include "tpapplogger.h"
#include "common/CyclicLogWrite.h"
#include "SAMClientNotifierTPAppLogger.h"
#include "SamFunctionController.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

static const std::string SAM_TYPE_LOGGING = "LoggingL1";
static const std::string SAM_TYPE_DEBUGGING = "DebuggingL1";

SAMClientNotifierTPAppLogger* SAMClientNotifierTPAppLogger::m_instance = nullptr;
uint32_t SAMClientNotifierTPAppLogger::m_counter = 0;

// Function list for each SAM type
const std::map<std::string, std::vector<int>> SamFunctionTbl {
    { SAM_TYPE_LOGGING,     {TLD_SAM_FUNCTION_USBEXPORT}},
    { SAM_TYPE_DEBUGGING,   {TLD_SAM_FUNCTION_USBEXPORT}}
};

/**
 * Constructor
 */
SAMClientNotifierTPAppLogger::SAMClientNotifierTPAppLogger()
{
}

/**
 * Destructor
 */
SAMClientNotifierTPAppLogger::~SAMClientNotifierTPAppLogger()
{
}

SAMClientNotifierTPAppLogger& SAMClientNotifierTPAppLogger::getInstance()
{
    TLD_INFO_LOG("[SAMClientNotifierTPAppLogger::%s(%d)] start", __FUNCTION__, __LINE__);
    if (m_instance == nullptr)
    {
        TLD_INFO_LOG("[SAMClientNotifierTPAppLogger::%s(%d)] creating instance", __FUNCTION__, __LINE__);
        m_instance = new SAMClientNotifierTPAppLogger();
    }

    return *m_instance;
}

/**
 * Notify SAM status
 *
 * @param[in] data - SAM Type string
 * @param[in] enabled - true: enable, false: disable
 * @return void
 */
void SAMClientNotifierTPAppLogger::notify(bool enableFeature, uint32_t counter)
{
    if (counter >= m_counter)
    {
        TLD_INFO_LOG("[SAMClientNotifierTPAppLogger::%s(%d)] counter increased", __FUNCTION__, __LINE__);
        m_counter = counter;

        std::vector<int> samFunction;
        if (enableFeature)
        {
            samFunction.push_back(TLD_SAM_FUNCTION_USBEXPORT);
        }

        TLD_INFO_LOG("[SAMClientNotifierTPAppLogger::%s(%d)] accepted %s", __FUNCTION__, __LINE__, enableFeature?"true":"false");
        SamFunctionController::getInstance().exportLogEnable(samFunction);
    }
    else
    {
        // Ignore notification
        TLD_WARN_LOG("[%s] Notification parameter disable.", __FUNCTION__);
    }

    TLD_INFO_LOG("[%s] end.", __FUNCTION__);
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
