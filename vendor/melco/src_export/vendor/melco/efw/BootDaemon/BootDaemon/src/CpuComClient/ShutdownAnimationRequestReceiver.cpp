/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownAnimationRequestReceiver.h"

#include "CpuCommands.h"

#include <BootDaemonLog.h>

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShutdownAnimationRequestReceiver::ShutdownAnimationRequestReceiver(IEventReceiver& eventReceiver)
    : mEventReceiver{eventReceiver}
{
}

void ShutdownAnimationRequestReceiver::onReceive(
    const com::mitsubishielectric::ahu::common::CpuCommand& command,
    const std::vector<uint8_t>&)
{
    if (command == DISPLAY_SHUTDOWN_ANIMATION_REQUEST) {
        MLOGI(LogFuncId::BOOTD,
              LogId::ShutdownAnimationRequestReceiver_displayShutdownAnimationRequest);
        mEventReceiver.onEventReceived(common::InBootdEvent::displayShutdownAnimationRequest);
    }
    else if (command == CANCEL_SHUTDOWN_ANIMATION_REQUEST) {
        MLOGI(LogFuncId::BOOTD,
              LogId::ShutdownAnimationRequestReceiver_hideShutdownAnimationRequest);
        mEventReceiver.onEventReceived(common::InBootdEvent::cancelShutdownAnimationRequest);
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::ShutdownAnimationRequestReceiver_invalid_command,
              command.first, command.second);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
