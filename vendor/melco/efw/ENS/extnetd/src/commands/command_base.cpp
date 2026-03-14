/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "commands/command_base.h"
#include "extnetdlog.h"

#include <algorithm>
#include <string.h>  // strtok_r

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

using std::copy_n;
using std::string;
using std::vector;

Command::Command(const string& args) noexcept
    : args_{args}
{
}

std::string Command::toString() const noexcept { return getArgs(); }

const std::string& Command::getArgs() const noexcept { return args_; }

Command::~Command() = default;

vector<string> Command::tokenize(const string& command, const char* delim) noexcept
{
    using namespace constant;

    vector<string> tokens;
    char buffer[MAX_CMD_LEN];
    char* save;
    char* next = buffer;
    char* token = save = nullptr;

    if (!command.empty() && command.size() < MAX_CMD_LEN) {
        copy_n(command.cbegin(), MAX_CMD_LEN, &buffer[0]);
        token = strtok_r(next, delim, &save);
        try {
            while (token) {
                tokens.emplace_back(token);

                token = strtok_r(nullptr, delim, &save);
                if (tokens.size() > MAX_CMD_ARGS) {
                    MLOGW(Command_Tokenize_MaxArgsCount);
                    tokens.clear();
                    break;
                }
            }
        }
        catch (const std::exception& /*ex*/) {
            // should not be here
        }
    }
    else {
        if (command.empty()) {
            MLOGW(Command_Tokenize_CmdIsEmpty);
        }
        else {
            MLOGW(Command_Tokenize_CmdTooLarge, command.size());
        }
    }
    // NRVO
    return tokens;
}

Command::ApiWrapperPtr Command::apiWrapper_;

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
