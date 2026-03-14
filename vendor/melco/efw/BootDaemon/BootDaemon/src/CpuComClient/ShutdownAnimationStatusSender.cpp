/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownAnimationStatusSender.h"

#include "CpuCommands.h"

#include <BootDaemonLog.h>

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

static const uint8_t SHUTDOWN_ANIMATION_DATA_TYPE = 13;

static const std::vector<uint8_t> HIDE_DATA = {SHUTDOWN_ANIMATION_DATA_TYPE, 0, 0};
static const std::vector<uint8_t> SHOW_DATA = {SHUTDOWN_ANIMATION_DATA_TYPE, 0, 1};

ShutdownAnimationStatusSender::ShutdownAnimationStatusSender(
    std::shared_ptr<cpucom::v2::ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void ShutdownAnimationStatusSender::sendShutdownAnimationShow()
{
    MLOGI(LogFuncId::BOOTD, LogId::ShutdownAnimationStatusSender_shutdownAnimationShow);
    mCpuCom->send(MAIN_STATUS_CHANGE_NOTIFICATION, SHOW_DATA);
}

void ShutdownAnimationStatusSender::sendShutdownAnimationHide()
{
    MLOGI(LogFuncId::BOOTD, LogId::ShutdownAnimationStatusSender_shutdownAnimationHide);
    mCpuCom->send(MAIN_STATUS_CHANGE_NOTIFICATION, HIDE_DATA);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
