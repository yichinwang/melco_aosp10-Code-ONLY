/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UEventObserverUtility.h"
#include "UEventObserver.h"
#include <iostream>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fw {
namespace cms {
namespace cmsd {

bool UEventObserverUtility::matchEvent(const std::string& message)
{
    bool result = false;

    /** Android dev path*/
    const std::string usbStateMatch = "/devices/virtual/android_usb/android0";

    if ((message.find(usbStateMatch) != std::string::npos)) {
        logger_->i(ILogger::kUeventObserver, "Event matched");
        result = true;
    } else if ((message.find("add@") != std::string::npos)) {
        std::string log = "Event matched: " + message;
        logger_->i(ILogger::kUeventObserver, log);
        result = true;
    }

    return result;
}

void UEventObserverUtility::onEventUtility(IServerSocketController& controller)
{
    char buffer[1024];
    int length = mEvent->waitEvent(buffer, sizeof(buffer) - 1);
    if (length <= 0) {
        logger_->w(ILogger::kUeventObserver, "Event zero length");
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
        logger_->i(ILogger::kUeventObserver, "UEvent_ReceivedEvent");
        CmsSocketMsg msg(UEVENT_MSG);
        msg.SetPayload(std::vector<uint8_t>(receivedMessage.begin(), receivedMessage.end()));
        controller.SendMsg(msg);
        logger_->i(ILogger::kUeventObserver, "UEvent_WaitForEvent");
    }
}

} //cmsd
} //cms
} //fw
} //ahu
} //mitsubishielectic
} //com
