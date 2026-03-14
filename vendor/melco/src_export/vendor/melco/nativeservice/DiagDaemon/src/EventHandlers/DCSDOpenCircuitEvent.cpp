/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DCSDMessenger.h"
#include "DCSDOpenCircuitEvent.h"
#include "../DiagDaemonLog.h"
#include "../DtcManager.h"
#include "../uEvent/UEventObserver.h"
#include "Log.h"
#include <condition_variable>
#include <mutex>
#include <regex>
#include <sys/stat.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

using com::mitsubishielectric::ahu::common::Messenger;

DCSDOpenCircuitEvent::DCSDOpenCircuitEvent(const std::string& name)
    : Event(name)
    , mStatus(DCSD_CURRENT_OPEN)
    , mMessenger(DCSDMessenger::getInstance())
{
}

DCSDOpenCircuitEvent::~DCSDOpenCircuitEvent()
{
    mMessenger->disconnect();
    MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Disconnect);
}

void DCSDOpenCircuitEvent::onGetResult(bool result)
{
    MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Received_Status, result);
    std::unique_lock<std::mutex> lock(check);
    if (result) {
        if (mStatus != DCSD_CURRENT_OKAY) {
            MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Status_Changed);
            mStatus = DCSD_CURRENT_OKAY;
        }
    }
    else {
        if (mStatus != DCSD_CURRENT_OPEN) {
            MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Status_Changed);
            mStatus = DCSD_CURRENT_OPEN;
        }
    }
    checkExit_.notify_all();
}

void DCSDOpenCircuitEvent::start()
{
    std::thread t(&DCSDOpenCircuitEvent::threadRunner, this);
    t.detach();
    MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Started);
}

void DCSDOpenCircuitEvent::threadRunner()
{
    while (1) {
        MLOGV(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_WaitForNewEvent);
        std::unique_lock<std::mutex> lock(check);
        checkExit_.wait(lock);
        notifyObserver();
    }
}

void DCSDOpenCircuitEvent::notifyObserver()
{
    mManager->notificationHandler(DCSDOpenCircuitName, mStatus);
    MLOGW(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Dtc_Notified);
}

void DCSDOpenCircuitEvent::eventSetup()
{
    MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Event_Setup);
    mManager = DtcManager::create();

    mMessenger->setMessageHandler(dscd_server::Commands::DisplayStateChanged,
                                  &DCSDOpenCircuitEvent::onGetResult, this);
    bool result = mMessenger->connect();

    MLOGI(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_Messages_Connect, result);
    start();
}

int DCSDOpenCircuitEvent::getCurrentState()
{
    MLOGD(common::FunctionID::diag_daemon, DCSDOpenCircuitEvent_getCurrentState);
    return mStatus;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
