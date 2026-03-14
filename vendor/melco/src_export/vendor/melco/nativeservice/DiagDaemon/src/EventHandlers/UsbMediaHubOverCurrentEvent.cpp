/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UsbMediaHubOverCurrentEvent.h"
#include "../DiagDaemonLog.h"
#include "../DtcManager.h"
#include "../uEvent/UEventObserver.h"
#include "Log.h"
#include <condition_variable>
#include <fstream>
#include <mutex>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

UsbMediaHubOverCurrentEvent::UsbMediaHubOverCurrentEvent(const std::string& name)
    : Event(name)
    , mStatus(USB_MEDIA_HUB_CURRENT_NORMAL)
{
}

UsbMediaHubOverCurrentEvent::~UsbMediaHubOverCurrentEvent() {}

void UsbMediaHubOverCurrentEvent::start()
{
    std::thread t(&UsbMediaHubOverCurrentEvent::threadRunner, this);
    t.detach();
    MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_Started);
}

void UsbMediaHubOverCurrentEvent::threadRunner()
{
    auto& uEventObserver = UEventObserver::getInstance();

    while (1) {
        MLOGV(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_WaitForNextEvent);
        std::unique_lock<std::mutex> lock(uEventObserver.getMutex());
        uEventObserver.getConVar().wait(lock);
        std::string receivedMessage = uEventObserver.getMessage();
        if (isItTargetMessage(receivedMessage)) {
            int status = getReceivedStatus(receivedMessage);
            MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_ReceivedStatus, status);
            if (status != mStatus) {
                MLOGI(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_StatusChanged);
                mStatus = status;
                notifyObserver();
            }
        }
    }
}

void UsbMediaHubOverCurrentEvent::notifyObserver()
{
    mManager->notificationHandler(UsbMediaHubOverCurrentName, mStatus);
    MLOGW(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_DtcManagerNotified);
}

void UsbMediaHubOverCurrentEvent::eventSetup()
{
    MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_SetupEvent);
    mManager = DtcManager::create();
    start();
}

bool UsbMediaHubOverCurrentEvent::isItTargetMessage(const std::string& message) const
{
    bool result = false;

    /** USB VBUS current monitoring*/
    std::string busUsbDevPath = "/devices/platform/soc/a600000.ssusb";

    /** VBUS current monitoring environment*/
    std::string vBusOverCurrentStatus = "VBUS_OVERCURRENT";
    std::string vBusRecoveredStatus = "VBUS_RECOVERED";

    if ((message.find(busUsbDevPath) != std::string::npos) &&
        (message.find(vBusOverCurrentStatus) != std::string::npos ||
         message.find(vBusRecoveredStatus) != std::string::npos)) {
        result = true;
        MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_ItIsTargetMessage);
    }

    return result;
}

int UsbMediaHubOverCurrentEvent::getReceivedStatus(const std::string& message) const
{
    std::string mediaHubCurrentNormal = "VBUS_RECOVERED";
    std::string mediaHubCurrentOver = "VBUS_OVERCURRENT";

    int result = USB_MEDIA_HUB_CURRENT_NORMAL;

    if (message.find(mediaHubCurrentNormal) != std::string::npos) {
        result = USB_MEDIA_HUB_CURRENT_NORMAL;
    }
    else if (message.find(mediaHubCurrentOver) != std::string::npos) {
        result = USB_MEDIA_HUB_CURRENT_OVER;
    }

    return result;
}

int UsbMediaHubOverCurrentEvent::getCurrentState()
{
    std::ifstream driverNode;
    std::string path = "/sys/devices/platform/soc/a600000.ssusb/usb_oc_detect";

    MLOGD(common::FunctionID::diag_daemon, LogID::UsbMediaHubOverCurrent_getCurrentState);
    driverNode.open(path.c_str(), std::ios::in);
    if (!driverNode) {
        MLOGE(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_CantGetNewValue);
    }

    mStatus =
        driverNode.get() == char('1') ? USB_MEDIA_HUB_CURRENT_OVER : USB_MEDIA_HUB_CURRENT_NORMAL;

    driverNode.close();
    MLOGD(common::FunctionID::diag_daemon, UsbMediaHubOverCurrent_GetNewValue, mStatus);

    return mStatus;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
