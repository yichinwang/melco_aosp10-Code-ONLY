/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UsbMediaHubOpenCircuitEvent.h"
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

UsbMediaHubOpenCircuitEvent::UsbMediaHubOpenCircuitEvent(const std::string& name)
    : Event(name)
    , mStatus(USB_MEDIA_HUB_PRESENT)
{
}

UsbMediaHubOpenCircuitEvent::~UsbMediaHubOpenCircuitEvent() {}

void UsbMediaHubOpenCircuitEvent::start()
{
    std::thread t(&UsbMediaHubOpenCircuitEvent::threadRunner, this);
    t.detach();
    MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_Started);
}

void UsbMediaHubOpenCircuitEvent::threadRunner()
{
    auto& uEventObserver = UEventObserver::getInstance();

    if (!isMediaHubAvailable()) {
        MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_AbsentOnStart);
        mStatus = USB_MEDIA_HUB_ABSENT;
        notifyObserver();
    }
    else {
        mStatus = USB_MEDIA_HUB_PRESENT;
    }

    while (1) {
        MLOGV(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_WaitForNextEvent);
        std::unique_lock<std::mutex> lock(uEventObserver.getMutex());
        uEventObserver.getConVar().wait(lock);
        std::string receivedMessage = uEventObserver.getMessage();
        if (isItTargetMessage(receivedMessage)) {
            int status = getReceivedStatus(receivedMessage);
            MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_ReceivedStatus, status);
            if (status != mStatus) {
                MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_StatusChanged);
                mStatus = status;
                notifyObserver();
            }
        }
    }
}

void UsbMediaHubOpenCircuitEvent::notifyObserver()
{
    mManager->notificationHandler(UsbMediaHubOpenCircuitName, mStatus);
    MLOGW(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_DtcManagerNotified);
}

void UsbMediaHubOpenCircuitEvent::eventSetup()
{
    MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_SetupEvent);
    mManager = DtcManager::create();
    start();
}

bool UsbMediaHubOpenCircuitEvent::isItTargetMessage(const std::string& message) const
{
    std::regex regexSubsystem("^.+ SUBSYSTEM=extcon( .+)?$");
    std::regex regexName("^.+ NAME=usb\\d+-harness( .+)?$");
    std::regex regexAction("^.+ ACTION=change( .+)?$");

    if (regex_match(message, regexSubsystem) && regex_match(message, regexName) &&
        regex_match(message, regexAction)) {
        MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_ItIsTargetMessage);
        return true;
    }

    return false;
}

int UsbMediaHubOpenCircuitEvent::getReceivedStatus(const std::string& message) const
{
    std::regex regex("^.+ STATE=USB-HOST=([0|1])( .+)?");
    std::smatch match;

    if (regex_match(message, match, regex)) {
        if ("0" == match[1].str()) {
            MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_receivedActionRemove);
            return USB_MEDIA_HUB_ABSENT;
        }
        else if ("1" == match[1].str()) {
            MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_receivedActionAdd);
            return USB_MEDIA_HUB_PRESENT;
        }
    }

    return mStatus;
}

bool UsbMediaHubOpenCircuitEvent::isMediaHubAvailable() const
{
    std::string mediaHubNode3 = "/sys/bus/usb/drivers/dabridge/3-1.5:1.0";
    std::string mediaHubNode1 = "/sys/bus/usb/drivers/dabridge/1-1.5:1.0";
    bool result = false;
    struct stat buffer3;
    struct stat buffer1;

    if (stat(mediaHubNode3.c_str(), &buffer3) == 0) {
        MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_mediaHub3_present);
        result = true;
    }
    else if ((stat(mediaHubNode1.c_str(), &buffer1) == 0)) {
        MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_mediaHub1_present);
        result = true;
    }
    else {
        MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_mediaHub_absent);
    }

    return result;
}

int UsbMediaHubOpenCircuitEvent::getCurrentState()
{
    MLOGD(common::FunctionID::diag_daemon, LogID::UsbMediaHubOpenCircuit_getCurrentState);

    if (!isMediaHubAvailable()) {
        mStatus = USB_MEDIA_HUB_ABSENT;
    }
    else {
        mStatus = USB_MEDIA_HUB_PRESENT;
    }

    MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOpenCircuit_GetNewValue, mStatus);

    return mStatus;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
