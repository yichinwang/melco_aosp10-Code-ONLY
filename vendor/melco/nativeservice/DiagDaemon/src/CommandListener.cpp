/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CommandListener.h"
#include "DiagDaemonLog.h"
#include "EventHandlers/EventNames.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

const CpuCommand CommandListener::COMMAND_DTC_CLEAR_NOTIFICATION = {0xD2, 0x86};
const CpuCommand CommandListener::COMMAND_DTC_GENERAL_ENABLE = {0xD2, 0x87};
const CpuCommand CommandListener::COMMAND_SHUTDOWN = {0x71, 0x83};

CommandListener::CommandListener(
    std::map<std::string, std::function<void(const std::vector<uint8_t>&)>>& handlersMap)
    : mHandlersMap(handlersMap)
{
}

CommandListener::~CommandListener() {}

void CommandListener::onReceiveCommand(const common::CpuCommand& command,
                                       const std::vector<uint8_t>& data)
{
    if (command == COMMAND_DTC_CLEAR_NOTIFICATION) {
        MLOGI(common::FunctionID::diag_daemon, LogID::CpuComCommandListener_Received_ClearStatus);

        mHandlersMap.at(VCpuClearStatusName)(data);
    }
    else if (command == COMMAND_DTC_GENERAL_ENABLE) {
        MLOGI(common::FunctionID::diag_daemon, LogID::CpuComCommandListener_Received_GeneralEnable);

        mHandlersMap.at(VCpuSetGeneralEnableName)(data);
    }
    else if (command == COMMAND_SHUTDOWN) {
        MLOGI(common::FunctionID::diag_daemon, LogID::CpuComCommandListener_Received_ShutdownCode);

        mHandlersMap.at(VCpuSetGeneralEnableName)(std::vector<uint8_t>{1});
    }

    else {
        MLOGE(common::FunctionID::diag_daemon,
              LogID::CpuComCommandListener_Received_UnknownCommand);
    }
}
void CommandListener::onError(const common::CpuCommand& /*command*/, int /*errorCode*/)
{
    MLOGE(common::FunctionID::diag_daemon, LogID::CpuComCommandListener_Error);
}
}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

