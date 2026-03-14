/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "logdogd"

#include "LogdogDaemonVpdIf.h"
#include "externalif/RequestChecker.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogd {
namespace V1_0 {
namespace implementation {


bool RequestChecker::m_getLogSavingState = false;
bool RequestChecker::m_isLogSavingStateValue = false;


/**
 * Gets log saving state.
 *
 * @return 0: Saving log data process proceeding, 1: Saving process not proceeding
 */
Return<int32_t> LogdogDaemonVpdIf::getLogSavingState() {

    LDD_DEBUG_LOG("[LogdogDaemonVpdIf::%s(%d)] start.", __FUNCTION__, __LINE__);

    int32_t iRet = 1;
    RequestChecker::setGetLogSavingState(true);

    int count = 0;
    while(1)
    {
        usleep(5 * 1000); 
        count++;

        
        if (!RequestChecker::isGetLogSavingState()) 
        {
            if (RequestChecker::getIsLogSavingStateValue())
            {
                
                iRet = 0;
            }
            break;
        }
        if (count>20)
        {
            
            
            iRet = 0;
            LDD_ERROR_LOG("[LogdogDaemonVpdIf::%s] responce timeout !", __FUNCTION__);
            break;
        }
    }

    LDD_DEBUG_LOG("[LogdogDaemonVpdIf::%s(%d)] end. return[%d]", __FUNCTION__, __LINE__, iRet);
    return iRet;
}

/**
 * Provides class instance of LogdogDaemonVpdIf
 */
LogdogDaemonVpdIf *LogdogDaemonVpdIf::getInstance() {
    return new LogdogDaemonVpdIf();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace logdogd
}  // namespace ahu
}  // namespace mitsubishielectric
