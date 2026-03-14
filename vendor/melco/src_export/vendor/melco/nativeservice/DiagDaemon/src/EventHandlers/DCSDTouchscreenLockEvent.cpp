/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DCSDTouchscreenLockEvent.h"
#include "DiagDaemonLog.h"
#include "DtcManager.h"
#include "Log.h"
#include "uEvent/UEventObserver.h"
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

DCSDTouchscreenLockEvent::DCSDTouchscreenLockEvent(const std::string& name)
    : Event(name)
    , mStatus(DCSD_SCREEN_OKAY)
    , mMessenger(DCSDMessenger::getInstance())
{
}

DCSDTouchscreenLockEvent::~DCSDTouchscreenLockEvent()
{
    mMessenger->disconnect();
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Disconnect);
}

void DCSDTouchscreenLockEvent::onGetLock(bool status)
{
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Received_Lock);
    if (!status) {
        mStatus = DCSD_SCREEN_LOCKED;
        std::unique_lock<std::mutex> lock(mCheck);
        mCheckExit.notify_all();
    }
}

void DCSDTouchscreenLockEvent::onGetRelease(bool status)
{
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Received_Release);
    if (!status) {
        mStatus = DCSD_SCREEN_OKAY;
        std::unique_lock<std::mutex> lock(mCheck);
        mCheckExit.notify_all();
    }
}

void DCSDTouchscreenLockEvent::start()
{
    std::thread t(&DCSDTouchscreenLockEvent::threadRunner, this);
    t.detach();
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Started);
}

void DCSDTouchscreenLockEvent::threadRunner()
{
    while (1) {
        MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_WaitForNewEvent);
        std::unique_lock<std::mutex> lock(mCheck);
        mCheckExit.wait(lock);
        notifyObserver();
    }
}

void DCSDTouchscreenLockEvent::notifyObserver()
{
    mManager->notificationHandler(DCSDTouchscreenName, mStatus);
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Dtc_Notified);
}

void DCSDTouchscreenLockEvent::eventSetup()
{
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Event_Setup);
    mManager = DtcManager::create();

    mMessenger->setMessageHandler(dscd_server::Commands::ScreenTouchDelayReached,
                                  &DCSDTouchscreenLockEvent::onGetLock, this);
    mMessenger->setMessageHandler(dscd_server::Commands::ScreenTouchReleased,
                                  &DCSDTouchscreenLockEvent::onGetRelease, this);

    bool result = mMessenger->connect();

    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_Messages_Connect, result);
    start();
}

int DCSDTouchscreenLockEvent::getCurrentState()
{
    MLOGI(common::FunctionID::diag_daemon, DCSDTouchscreenLockEvent_getCurrentState);
    return mStatus;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
