/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchScreenLockedEvent.h"
#include "../DiagDaemonLog.h"
#include "../DtcManager.h"
#include "../uEvent/UEventObserver.h"
#include "Log.h"
#include <condition_variable>
#include <dirent.h>
#include <fstream>
#include <mutex>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

TouchScreenLockedEvent::TouchScreenLockedEvent(const std::string& name)
    : Event(name)
    , mStatus(TS_UNLOCKED)
{
}

TouchScreenLockedEvent::~TouchScreenLockedEvent() {}

void TouchScreenLockedEvent::start()
{
    std::thread t(&TouchScreenLockedEvent::threadRunner, this);
    t.detach();
    MLOGI(common::FunctionID::diag_daemon, TouchscreenLockedEvent_Started);
}

void TouchScreenLockedEvent::threadRunner()
{
    auto& uEventObserver = UEventObserver::getInstance();

    while (1) {
        MLOGV(common::FunctionID::diag_daemon, TouchscreenLockedEvent_WaitForNextEvent);
        std::unique_lock<std::mutex> lock(uEventObserver.getMutex());
        uEventObserver.getConVar().wait(lock);
        std::string receivedMessage = uEventObserver.getMessage();
        if (isItTargetMessage(receivedMessage)) {
            int status = getReceivedStatus(receivedMessage);
            MLOGD(common::FunctionID::diag_daemon, TouchscreenLockedEvent_ReceivedStatus, status);
            if (status != mStatus) {
                MLOGI(common::FunctionID::diag_daemon, TouchscreenLockedEvent_StatusChanged);
                mStatus = status;
                notifyObserver();
            }
        }
    }
}

void TouchScreenLockedEvent::notifyObserver()
{
    mManager->notificationHandler(TouchScreenLockedName, mStatus);
    MLOGW(common::FunctionID::diag_daemon, TouchscreenLockedEvent_DtcManagerNotified);
}

void TouchScreenLockedEvent::eventSetup()
{
    MLOGD(common::FunctionID::diag_daemon, TouchscreenLockedEvent_SetupEvent);
    mManager = DtcManager::create();
    start();
}

bool TouchScreenLockedEvent::isItTargetMessage(const std::string& message) const
{
    bool result = false;
    std::string devTouchScreen = "/devices/platform/soc/88c000.i2c/i2c-3/3-004b";
    std::string touchEnvVar = "TS_EVENT=";

    if (message.find(devTouchScreen) != std::string::npos &&
        message.find(touchEnvVar) != std::string::npos) {
        result = true;
        MLOGD(common::FunctionID::diag_daemon, TouchscreenLockedEvent_ItIsTargetMessage);
    }

    return result;
}

int TouchScreenLockedEvent::getReceivedStatus(const std::string& message) const
{
    std::string touchLockedUp = "Touchscreen lock up";
    std::string touchUnlocked = "Touchscreen unlocked";

    int result = TS_UNLOCKED;

    if (message.find(touchLockedUp) != std::string::npos) {
        result = TS_LOCKED;
    }
    else if (message.find(touchUnlocked) != std::string::npos) {
        result = TS_UNLOCKED;
    }

    return result;
}

int TouchScreenLockedEvent::getCurrentState()
{
    std::ifstream driverNode;
    std::string path = "/sys/class/input/";

    MLOGD(common::FunctionID::diag_daemon, LogID::TouchscreenLockedEvent_getCurrentState);

    int status = 0;

    struct dirent* entry;
    const std::unique_ptr<DIR, decltype(&closedir)> dp(opendir(path.c_str()), &closedir);

    while ((entry = readdir(dp.get()))) {
        std::string search_path = path + entry->d_name + "/device/locked";
        driverNode.open(search_path, std::ios::in);
        mStatus = driverNode.get() == char('1') ? TS_LOCKED : TS_UNLOCKED;
        status = 1;
        driverNode.close();
    }

    if (status == 0) {
        MLOGD(common::FunctionID::diag_daemon, TouchscreenLockedEvent_CantGetNewValue);
    }

    MLOGD(common::FunctionID::diag_daemon, TouchscreenLockedEvent_GetNewValue, mStatus);

    return mStatus;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
