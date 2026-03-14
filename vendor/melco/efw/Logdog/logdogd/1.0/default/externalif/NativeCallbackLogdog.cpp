/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "NativeCallbackLogdog.h"
#include "../MainFunction.h"
#include <iostream>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


NativeCallbackLogdog::NativeCallbackLogdog()
{
    
};


NativeCallbackLogdog::~NativeCallbackLogdog()
{
    std::cout << "+NativeCallbackLogdog::~NativeCallbackLogdog" << std::endl;
    std::cout << "-NativeCallbackLogdog::~NativeCallbackLogdog" << std::endl;
}

void NativeCallbackLogdog::onSystemStateChange(EVpdState state) {
    LDD_INFO_LOG("[%s] start. state[%d]", __FUNCTION__, state);
    if (state == EVpdState::APP_STOP)
    {
        LDD_INFO_LOG("[%s] MainFunction Abort exec.", __FUNCTION__);
        MainFunction::getInstance()->notifyMainFunctionAppStop();
    }
    else if (state == EVpdState::APP_RESUME  ||
             state == EVpdState::APP_RESTART)
    {
        LDD_INFO_LOG("[%s] logdogd main() Restart exec.", __FUNCTION__);
        MainFunction::getInstance()->notifyMainFunctionRestart();
    }
    LDD_INFO_LOG("[%s] end.", __FUNCTION__);
}

}
}
}
