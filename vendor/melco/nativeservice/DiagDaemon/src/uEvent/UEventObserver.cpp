/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <string>
#include <thread>

#include "../DiagDaemonLog.h"
#include "Log.h"
#include "UEvent.h"
#include "UEventObserver.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

UEventObserver& UEventObserver::getInstance()
{
    static UEventObserver mInstance;
    return mInstance;
}

std::string UEventObserver::getMessage() const { return currentMessage; }

std::mutex& UEventObserver::getMutex() { return mutex; }

std::condition_variable& UEventObserver::getConVar() { return conVar; }

void UEventObserver::startEventWait()
{
    if (!observerUtility.initEvent()) {
        MLOGE(common::FunctionID::diag_daemon, UEvent_InitFailure);
    }
    else {
        std::thread t(&UEventObserver::onEvent, this);
        t.detach();
        MLOGD(common::FunctionID::diag_daemon, UEvent_ThreadStarted);
    }
}

void UEventObserver::stop()
{
    MLOGD(common::FunctionID::diag_daemon, UEvent_ThreadTerminationRequest);
    mDoTerminate = true;
}

UEventObserver::UEventObserver()
    : observerUtility()
    , mDoTerminate(false)
{
}

void UEventObserver::onEvent()
{
    MLOGD(common::FunctionID::diag_daemon, UEvent_EnableEventReceiving);
    while (!mDoTerminate) {
        observerUtility.onEventUtility(getMutex(), currentMessage, getConVar());
    }
    MLOGD(common::FunctionID::diag_daemon, UEvent_ThreadTerminationDone);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
