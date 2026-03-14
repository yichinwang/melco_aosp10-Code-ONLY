/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <map>

#include "SAMClientNotifierLogdog.h"
#include "SamFunctionController.h"
#include "common/LogdogSerialLogWrite.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

static const std::string SAM_TYPE_LOGGING = "LoggingL2";
static const std::string SAM_TYPE_DEBUGGING = "DebuggingL2";

const std::map<std::string, std::vector<int>> SamFunctionTbl {
    { SAM_TYPE_LOGGING,     {LDD_SAM_FUNCTION_GETALLLOG, LDD_SAM_FUNCTION_USBMOVE}},
    { SAM_TYPE_DEBUGGING,   {LDD_SAM_FUNCTION_GETALLLOG, LDD_SAM_FUNCTION_USBMOVE}}
};


SAMClientNotifierLogdog::SAMClientNotifierLogdog()
{
};


SAMClientNotifierLogdog::~SAMClientNotifierLogdog()
{
}

void SAMClientNotifierLogdog::notify(const std::vector<uint8_t> &data, bool enabled)
{
    std::string stdString(data.begin(), data.end());

    LDD_INFO_LOG("[%s] start.(data:%s enable:%s)", __FUNCTION__, stdString.c_str(), enabled?"true":"false");

    
    LogdogSerialLogWrite::outputSamTypeNotification(stdString, enabled);

    if (enabled)
    {
        std::vector<int> samFunction;

        auto iter = SamFunctionTbl.find(stdString);
        if (iter != SamFunctionTbl.end())
        {
            samFunction = iter->second;
        }

        LDD_INFO_LOG("[%s] SAM change notification(samType:%s, funcNum:%d).", __FUNCTION__, stdString.c_str(), static_cast<int>(samFunction.size()));
    }
    else
    {
        LDD_WARN_LOG("[%s] Notification parameter disable.", __FUNCTION__);
    }

    LDD_INFO_LOG("[%s] end.", __FUNCTION__);
}

}
}
}
