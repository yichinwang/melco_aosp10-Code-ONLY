/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SwitchOnStatusNotificationReceiver.h"

#include "BootDaemonLog.h"
#include "CpuCommands.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SwitchOnStatusNotificationReceiver::SwitchOnStatusNotificationReceiver(
    IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void SwitchOnStatusNotificationReceiver::onReceive(
    const com::mitsubishielectric::ahu::common::CpuCommand& command,
    const std::vector<uint8_t>& data)
{
    if (command == SWITCHON_STATUS_NOTIFICATION) {
        if (!data.empty()) {
            sendEventFromData(data[0]);
        }
        else {
            MLOGW(LogFuncId::BOOTD, LogId::SwitchOnStatusNotificationReceiver_emptyData);
        }
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::SwitchOnStatusNotificationReceiver_invalid_command,
              command.first, command.second);
    }
}

void SwitchOnStatusNotificationReceiver::sendEventFromData(uint8_t data) const
{
    switch (data) {
    case 0:
        mEventReceiver.onEventReceived(common::InBootdEvent::switchOnStatus_false);
        MLOGI(LogFuncId::BOOTD, LogId::SwitchOnStatusNotificationReceiver_switchOnStatus_false);
        break;
    case 1:
        mEventReceiver.onEventReceived(common::InBootdEvent::switchOnStatus_true);
        MLOGI(LogFuncId::BOOTD, LogId::SwitchOnStatusNotificationReceiver_switchOnStatus_true);
        break;
    default:
        MLOGW(LogFuncId::BOOTD, LogId::SwitchOnStatusNotificationReceiver_outOfRangeData, data);
        break;
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
