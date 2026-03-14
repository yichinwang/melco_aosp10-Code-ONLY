/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AtParser.h"
#include <algorithm>
#include <cctype>
#include <string>
#include <utility>

AtParser::AtParser()
    : mAtCommands()
{
}

AtParser::~AtParser() {}

void AtParser::registerAtCommand(std::string name, AtCommand* cmd) { mAtCommands[name] = cmd; }

Response AtParser::parseAtCommand(std::vector<char>& command, std::string& response)
{
    Response ret = OK;
    Action action = AT_EXECUTE;
    std::string cmd_name;
    std::string cmd_params;
    AtCommand* cmd = nullptr;
    unsigned int cmd_end = command.size();
    int write_start = 0;

    if (cmd_end < 1) {
        std::cout << "Simple check modem command" << std::endl;
        return OK;
    }

    for (std::vector<char>::size_type i = 0; i != command.size(); i++) {
        if (command[i] == '?') {
            cmd_end = i;
            action = AT_READ;
            break;
        }
        else if (command[i] == '=') {
            cmd_end = i;
            if (i < (command.size() - 1)) {
                if (command[i + 1] == '?') {
                    cmd_end++;
                    action = AT_TEST;
                    break;
                }
                else {
                    write_start = i + 1;
                    action = AT_WRITE;
                    break;
                }
            }
            else {
                std::cout << "Incorrect command, nothing after '='" << std::endl;
                return ERROR;
            }
        }
        else if (isdigit(command[i])) {
            // This should be an execute command with some parameter, e.g. atv0,
            // but keep parsing the line since it still could be write command, e.g. ats7=n
            cmd_end = i;
            write_start = i;
            action = AT_EXECUTE;
            // break;
        }
        else if (command[i] == '*') {
            // Only dial command goes here
            cmd_end = i;
            write_start = i;
            action = AT_EXECUTE;
            break;
        }
    }

    // extract command name
    cmd_name = std::string(command.begin(), command.begin() + cmd_end);

    std::transform(cmd_name.begin(), cmd_name.end(), cmd_name.begin(), ::toupper);

    try {
        std::cout << "COMMAND NAME " << cmd_name << std::endl;
        cmd = mAtCommands.at(cmd_name);
    }
    catch (const std::out_of_range& oor) {
        std::cout << "Command is not supported" << std::endl;
        return ERROR;
    }

    if (cmd == nullptr) {
        std::cout << "Command is not supported" << std::endl;
        return ERROR;
    }

    std::cout << "Command name: " << cmd_name
              << " action: " << static_cast<typename std::underlying_type<Action>::type>(action)
              << std::endl;

    switch (action) {
    case AT_EXECUTE:
        if (write_start > 0) {
            cmd_params =
                std::string(command.begin() + write_start, command.begin() + command.size());
        }
        ret = cmd->execCmd(cmd_params, response);
        break;
    case AT_READ:
        if (cmd_end < (command.size() - 1)) {
            // some unexpected chars after the read cmd ?
            ret = ERROR;
        }
        else {
            ret = cmd->getCmd(response);
        }
        break;
    case AT_TEST:
        if (cmd_end < (command.size() - 1)) {
            // some unexpected chars after the test cmd =?
            ret = ERROR;
        }
        else {
            ret = cmd->testCmd(response);
        }
        break;
    case AT_WRITE:
        cmd_params = std::string(command.begin() + write_start, command.begin() + command.size());
        ret = cmd->setCmd(cmd_params);
        break;
    default:
        ret = ERROR;
        break;
    }

    return ret;
}
