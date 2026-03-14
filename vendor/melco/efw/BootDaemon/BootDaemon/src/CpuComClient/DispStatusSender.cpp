/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DispStatusSender.h"

#include "CpuCommands.h"

#include <BootDaemonLog.h>

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

static const uint8_t DISP_STATUS_DATA_TYPE = 7;

static const std::vector<uint8_t> NORMAL_MODE_DATA = {DISP_STATUS_DATA_TYPE, 0, 2};
static const std::vector<uint8_t> SPLASHSCREEN_DATA = {DISP_STATUS_DATA_TYPE, 0, 9};

DispStatusSender::DispStatusSender(std::shared_ptr<cpucom::v2::ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void DispStatusSender::sendNormalMode()
{
    MLOGI(LogFuncId::BOOTD, LogId::DispStatusSender_normalMode);
    mCpuCom->send(MAIN_STATUS_CHANGE_NOTIFICATION, NORMAL_MODE_DATA);
}

void DispStatusSender::sendSplashscreenDisplay()
{
    MLOGI(LogFuncId::BOOTD, LogId::DispStatusSender_splashscreenDisplay);
    mCpuCom->send(MAIN_STATUS_CHANGE_NOTIFICATION, SPLASHSCREEN_DATA);
}

void DispStatusSender::sendDisplayOff()
{
    const std::vector<uint8_t> DISPLAY_OFF = {DISP_STATUS_DATA_TYPE, 0, 0};

    MLOGI(LogFuncId::BOOTD, LogId::DispStatusSender_sendDisplayOff);
    mCpuCom->send(MAIN_STATUS_CHANGE_NOTIFICATION, DISPLAY_OFF);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
