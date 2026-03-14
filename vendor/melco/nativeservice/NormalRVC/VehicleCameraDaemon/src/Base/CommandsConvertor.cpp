/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CommandsConvertor.h"
#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::string CommandsConvertor::getLogCommand(const std::array<uint8_t, DIAG_COMMAND_SIZE>& command)
{
    std::string logCommand = "diag ";
    for (size_t i = 0; i < command.size(); ++i) {
        char tmpBuffer[6] = {0};
        snprintf(tmpBuffer, 6, "0x%02x ", command[i]);
        logCommand += tmpBuffer;
    }
    return logCommand;
}

std::string CommandsConvertor::getLogCommand(const common::CpuCommand& command)
{
    std::stringstream logCommand;
    logCommand << "cpu ";
    logCommand << "0x" << std::hex << std::uppercase << convertCpuCommand(command);
    return logCommand.str();
}

std::string CommandsConvertor::getLogCommand(const ELvdsMsgIds& command)
{
    std::string logCommand = "lvds ";
    logCommand += std::to_string(static_cast<int>(command));
    return logCommand;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
