/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyStartCompleteSender.h"

#include "CpuCommands.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyStartCompleteSender::EarlyStartCompleteSender(std::shared_ptr<cpucom::v2::ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void EarlyStartCompleteSender::sendEarlyStartComplete()
{
    MLOGI(LogFuncId::BOOTD, LogId::EarlyStartCompleteSender_sendEarlyStartComplete);
    mCpuCom->send(EARLY_START_COMPLETE_NOTIFICATION, {});
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
