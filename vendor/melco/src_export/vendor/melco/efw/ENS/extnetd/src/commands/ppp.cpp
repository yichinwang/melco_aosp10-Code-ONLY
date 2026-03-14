/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <algorithm>
#include <fstream>
#include <iterator>
#include <sstream>

#include "commands/ppp.h"
#include "extnetdlog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

const std::string PppCommand::NAME_OPTION = "name";
const std::string PppCommand::CHAPSECRETS_OPTION = "chapsecrets";

PppCommand::PppCommand(const std::string& args) noexcept
    : GenericShellCommand{constant::TOOL_PATHS[constant::ID_PPPD], args}
{
}

int PppCommand::execute() const noexcept
{
    try {
        auto tokens = tokenize(toolPath_ + getArgs(), "\"");
        tokens.pop_back();  // remove &
        auto argv = tokenize(tokens.at(0), " ");
        // in case if chat script contains doublequotes
        std::stringstream ss;
        std::copy(tokens.begin() + 1, tokens.end(), std::ostream_iterator<std::string>(ss, "\""));
        std::string chatArgs = ss.str();
        argv.push_back(chatArgs.substr(0, chatArgs.size() - 1));

        if (!checkNameOptionExists(argv)) {
            // Name option is not presented in the incoming command.
            // So PPP user name shall be parsed from chap-script file and
            // inserted to the PPP command.
            addNameOptionToCommand(argv);

            std::string updatedPppCmd;
            for (const auto& s : argv) {
                updatedPppCmd += s + " ";
            }
            MLOGI(PppCmd_ExecCmd, updatedPppCmd.c_str());
        }

        return execBackgroundCmd(argv);
    }
    catch (const std::exception& /*ex*/) {
        // Should not be here
    }
    return -1;
}

bool PppCommand::checkNameOptionExists(const std::vector<std::string>& args) const
{
    const auto it = std::find(args.cbegin(), args.cend(), NAME_OPTION);
    const bool optionExist = it != args.cend();

    MLOGI(PppCmd_NameOptionExists, optionExist ? "present" : "absent");

    return optionExist;
}

bool PppCommand::chapSecretFileExists(const std::string& filename) const noexcept
{
    bool fileExists{false};
    try {
        std::ifstream file{filename};

        fileExists = file.is_open();
        MLOGI(PppCmd_ChapSecretFileExists, fileExists ? "present" : "absent");
    }
    catch (const std::bad_alloc& /*ex*/) {
        // Should be not here
    }
    return fileExists;
}

bool PppCommand::getChapSecretsFileName(const std::vector<std::string>& args,
                                        std::string& filename) const
{
    const auto it = std::find(args.cbegin(), args.cend(), CHAPSECRETS_OPTION);
    const bool optionExist = it != args.cend();
    if (optionExist) {
        filename = args[it - args.cbegin() + 1];
        MLOGI(PppCmd_ChapSecretFileName, filename.c_str());
    }

    return optionExist && chapSecretFileExists(filename);
}

bool PppCommand::getPppUserNameFromFile(const std::string& filename, std::string& username) const
{
    try {
        std::ifstream file{filename};
        std::stringstream buffer;
        buffer << file.rdbuf();
        std::string line;

        while (std::getline(buffer, line)) {
            if (line.length() > 0 && line[0] != '#') {
                const char* whitespace = " \t\v\r\n";
                line.erase(0, line.find_first_not_of(whitespace));
                username = line.erase(line.find_first_of(whitespace), line.length());
                MLOGI(PppCmd_PppUserName, username.c_str());
                return true;
            }
        }
    }
    catch (const std::exception& /*ex*/) {
        // Should not be here
    }

    return false;
}

void PppCommand::addNameOptionToCommand(std::vector<std::string>& args) const
{
    std::string filename;
    if (getChapSecretsFileName(args, filename)) {
        std::string username;
        if (getPppUserNameFromFile(filename, username)) {
            std::vector<std::string>::iterator it;
            it = args.begin();
            args.insert(it + 4, NAME_OPTION);
            it = args.begin();
            args.insert(it + 5, username);
        }
    }
}

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
