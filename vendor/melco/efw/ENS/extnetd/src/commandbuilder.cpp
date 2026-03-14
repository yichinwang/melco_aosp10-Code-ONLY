/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "commandbuilder.h"
#include "apiwrapper.h"
#include "extnetdlog.h"
#include <regex>
#include <stdexcept>

#include "commands/generic_shell.h"
#include "commands/ioctl.h"
#include "commands/kill.h"
#include "commands/ppp.h"
#include "commands/secretshandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

using utils::ApiWrapper;
using namespace constant;
using namespace std::literals;

CommandBuilder::CommandBuilder(std::string&& rawCommand) noexcept
    : rawCommand_(std::move(rawCommand))
{
}

CommandBuilder::CommandBuilder(const std::string& rawCommand) noexcept
    : rawCommand_(rawCommand)
{
}

Command::Ptr CommandBuilder::prepareCommand() noexcept
{
    Command::Ptr result;
    MLOGI(CommandBuilder_PrepareCommand_Started);
    if (!rawCommand_.empty()) {
        MLOGI(CommandBuilder_PrepareCommand_RawCmd, rawCommand_.c_str());
        ExecId execId;
        size_t commandOffset;
        std::tie(execId, commandOffset) = getCommandId(rawCommand_);
        rawCommand_ = rawCommand_.substr(commandOffset);
        if (validateCommand(execId, rawCommand_)) {
            result = makeCommand(execId, rawCommand_);
            if (result) {
                MLOGI(CommandBuilder_PrepareCommand_PreparedCmd, result->toString().c_str());
            }
            else {
                MLOGW(CommandBuilder_PrepareCommand_CmdNotFound);
            }
        }
        else {
            MLOGW(CommandBuilder_PrepareCommand_ValidationFailed);
        }
    }
    else {
        MLOGW(CommandBuilder_PrepareCommand_CmdIsEmpty);
    }
    return result;
}

bool CommandBuilder::validateCommand(ExecId toolId, const std::string& toolArgs) noexcept
{
    MLOGI(CommandBuilder_ValidateCommand_Started, std::to_string(toolId).c_str(), toolArgs.c_str());
    bool result = false;
    if (toolId < ID_MAXVAL) {
        try {
            for (auto rule = VALIDATION_RULES[toolId]; *rule != nullptr; ++rule) {
                std::regex matchExpr{*rule};
                if (std::regex_match(toolArgs, matchExpr)) {
                    MLOGI(CommandBuilder_ValidateCommand_MatchedExpression);
                    result = true;
                    break;
                }
            }
        }
        catch (const std::regex_error& /*ex*/) {
            // should not be here
        }
    }
    else {
        MLOGW(CommandBuilder_ValidateCommand_InvalidCmdId);
    }
    MLOGI(CommandBuilder_ValidateCommand_Finished, result);
    return result;
}

std::pair<ExecId, size_t> CommandBuilder::getCommandId(const std::string& toolArgs) noexcept
{
    std::pair<ExecId, size_t> result{};
    // skips possible whitespace and queue ID
    size_t idOffset = toolArgs.find_first_not_of(' ');
    idOffset = toolArgs.find_first_of(' ', idOffset);
    ExecId id;
    size_t argsOffset;
    try {
        id = static_cast<ExecId>(std::stoul(toolArgs.substr(idOffset), &argsOffset));
        result = {id, idOffset + argsOffset};
    }
    catch (const std::exception& e) {
        MLOGW(CommandBuilder_GetCommand_Failed, e.what());
    }
    return result;
}

Command::Ptr CommandBuilder::makeCommand(ExecId toolId, const std::string& toolArgs) noexcept
{
    using namespace constant;
    using std::make_unique;

    Command::Ptr command;
    try {
        switch (toolId) {
        case ID_IPTOOL:
        case ID_IPTABLES:
            command = make_unique<GenericShellCommand>(TOOL_PATHS[toolId], toolArgs);
            break;
        case ID_KILL:
            command = make_unique<KillCommand>(toolArgs);
            break;
        case ID_PPPD:
            command = make_unique<PppCommand>(toolArgs);
            break;
        case ID_IOCTL:
            command = make_unique<IoctlCommand>(toolArgs);
            break;
        case ID_SECRETS:
            command = make_unique<SecretsHandler>(toolArgs);
            break;
        default:
            command = nullptr;
            break;
        }
    }
    catch (std::bad_alloc& /*ex*/) {
        // should never be here
    }

    return command;
}

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
