/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <limits.h>

#include "CpuComListener.h"
#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

void CpuComListener::onReceiveCommand(const CpuCommand& command, const std::vector<uint8_t>& data)
{
    uint64_t commandKey = makeKeyForCommand(command.first, command.second);
    auto element = mSubscribers.find(commandKey);
    if (element != mSubscribers.end()) {
        element->second.onReceiveCmd(command, data);
    }
}

void CpuComListener::subscribe(int command, int subCommand, ICpuCmdReceiver& cpuCmdReceiver)
{
    uint64_t commandKey = makeKeyForCommand(command, subCommand);
    mSubscribers.emplace(commandKey, cpuCmdReceiver);
}

uint64_t CpuComListener::makeKeyForCommand(int command, int subCommand) const
{
    return static_cast<uint64_t>(static_cast<uint64_t>(command)
                                     << CHAR_BIT * sizeof(CpuCommand::second) |
                                 static_cast<uint64_t>(subCommand));
}

void CpuComListener::onError(const CpuCommand& command, int errorCode)
{
    MLOGW(LogFuncId::VID, LogId::CpuComListener_onError_reciveErrorFromCpuComm, errorCode,
          command.first, command.second);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
