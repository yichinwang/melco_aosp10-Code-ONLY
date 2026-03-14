/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComListener.h"

#include <BootDaemonLog.h>

#include <Formater.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using com::mitsubishielectric::ahu::common::CpuCommand;

CpuComListener::CpuComListener(std::shared_ptr<cpucom::v2::ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void CpuComListener::onReceiveCommand(const CpuCommand& command, const std::vector<uint8_t>& data)
{
    MLOGI(LogFuncId::BOOTD, LogId::CpuComListener_onReceiveCommand, command.first, command.second,
          common::formatCollection(data));
    if (mSubscribers.count(command)) {
        mSubscribers[command]->onReceive(command, data);
    }
}

void CpuComListener::subscribe(const CpuCommand& command, ICpuCmdReceiver& receiver)
{
    if (mSubscribers.count(command) == 0) {
        mCpuCom->subscribe(command, std::bind(&CpuComListener::onReceiveCommand, this,
                                              std::placeholders::_1, std::placeholders::_2));
        mSubscribers[command] = &receiver;
        MLOGI(LogFuncId::BOOTD, LogId::CpuComListener_subscribedToCommand, command.first,
              command.second);
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::CpuComListener_already_subscribed, command.first,
              command.second);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
