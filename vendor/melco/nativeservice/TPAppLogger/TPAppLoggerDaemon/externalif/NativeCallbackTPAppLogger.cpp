/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include "tpapplogger.h"
#include "common/CyclicLogWrite.h"
#include "externalif/NativeCallbackTPAppLogger.h"
#include "MainFunction.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

/**
 * Constructor
 */
NativeCallbackTPAppLogger::NativeCallbackTPAppLogger()
{
}

/**
 * Destructor
 */
NativeCallbackTPAppLogger::~NativeCallbackTPAppLogger()
{
}

/**
 * Notify system status change
 *
 * @param[in] state - system state after change
 * @return void
 */
void NativeCallbackTPAppLogger::onSystemStateChange(EVpdState state)
{
    TLD_INFO_LOG("[%s] start. state[%d]", __FUNCTION__, state);
    CyclicLogWrite::LogOutI(LOGID_MAIN_SYSTEM_STATE_CHANGE, {static_cast<int>(state)});

    if (state == EVpdState::APP_STOP)
    {
        TLD_INFO_LOG("[%s] MainFunction Suspend exec.", __FUNCTION__);
        CyclicLogWrite::LogOutI(LOGID_MAIN_SUSPEND_NOTIFICATION);

        MainFunction::getInstance()->notifyMainFunctionAppStop();
    }
    else if ((state == EVpdState::APP_RESUME) ||
             (state == EVpdState::APP_RESTART))
    {
        TLD_INFO_LOG("[%s] MainFunction Restart exec.", __FUNCTION__);
        CyclicLogWrite::LogOutI(LOGID_MAIN_RESTART_NOTIFICATION);

        MainFunction::getInstance()->notifyMainFunctionRestart();
    }
    else
    {
        TLD_INFO_LOG("[%s] Ignore power status notifications.", __FUNCTION__);
    }

    TLD_INFO_LOG("[%s] end.", __FUNCTION__);
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
