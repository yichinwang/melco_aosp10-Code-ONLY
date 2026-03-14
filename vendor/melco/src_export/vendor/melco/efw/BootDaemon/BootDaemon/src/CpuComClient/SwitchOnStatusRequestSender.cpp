/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SwitchOnStatusRequestSender.h"

#include "BootDaemonLog.h"
#include "CpuCommands.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SwitchOnStatusRequestSender::SwitchOnStatusRequestSender(
    std::shared_ptr<cpucom::v2::ICpuCom> cpuCom)
    : mCpuCom{std::move(cpuCom)}
{
}

void SwitchOnStatusRequestSender::sendSwitchOnStatusRequest()
{
    MLOGI(LogFuncId::BOOTD, LogId::SwitchOnStatusRequestSender_send_switchOnStatusRequest);
    mCpuCom->send(SWITCHON_STATUS_REQUEST, {});
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
