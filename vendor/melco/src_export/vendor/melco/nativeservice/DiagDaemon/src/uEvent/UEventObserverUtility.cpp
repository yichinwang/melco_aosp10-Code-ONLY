/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UEventObserverUtility.h"
#include "UEventObserver.h"
#include <Log.h>
#include <iostream>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

bool UEventObserverUtility::matchEvent(const std::string& message)
{
    bool result = false;

    /** Touch screen device path*/
    std::string devTouchScreenDevPath = "/devices/platform/soc/88c000.i2c/i2c-3/3-004b";

    /** USB VBUS current monitoring*/
    std::string busUsbDevPath = "/devices/platform/soc/a600000.ssusb";

    /** Subsystem for USB open circuit detection*/
    std::string subsysExtcon = "SUBSYSTEM=extcon";

    if ((message.find(devTouchScreenDevPath) != std::string::npos) ||
        (message.find(busUsbDevPath) != std::string::npos) ||
        (message.find(subsysExtcon) != std::string::npos)) {
        MLOGD(common::FunctionID::diag_daemon, UEvent_EventMatched);
        result = true;
    }

    return result;
}

void UEventObserverUtility::onEventUtility(std::mutex& mutex,
                                           std::string& currentMessage,
                                           std::condition_variable& conVar)
{
    char buffer[1024];
    int length = mEvent->waitEvent(buffer, sizeof(buffer) - 1);
    if (length <= 0) {
        MLOGE(common::FunctionID::diag_daemon, UEvent_EventZeroLength);
        return;
    }

    // Gluing received message
    for (int i = 0; i < length; i++) {
        if (buffer[i] == '\0') {
            buffer[i] = ' ';
        }
    }
    buffer[length] = '\0';

    // Convert to std::string
    std::string receivedMessage(buffer, length);

    // Filtering uEvents received from kernel
    if (matchEvent(receivedMessage)) {
        MLOGD(common::FunctionID::diag_daemon, UEvent_ReceivedEvent);
        std::unique_lock<std::mutex> lk(mutex);
        currentMessage = receivedMessage;
        conVar.notify_all();
        MLOGD(common::FunctionID::diag_daemon, UEvent_WaitForEvent);
    }
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
