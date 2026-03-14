/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AtCommand.h"

AtCommand::AtCommand(std::string name, std::string description)
    : mCmdName(name)
    , mDescription(description)
{
    std::cout << "Create AT command: AT" << mCmdName << ", description: " << description
              << std::endl;
}

AtCommand::~AtCommand() {}

AtCommandsState AtCommand::mState = AtCommandsState();

const std::string& AtCommand::getCmdName() const { return mCmdName; }

const std::string& AtCommand::getDescription() const { return mDescription; }

Response AtCommand::setCmd(std::string& value)
{
    std::cout << __FUNCTION__ << " is not supported for " << mCmdName << std::endl;
    return ERROR;
}

Response AtCommand::getCmd(std::string& value)
{
    std::cout << __FUNCTION__ << " is not supported for " << mCmdName << std::endl;
    return ERROR;
}

Response AtCommand::testCmd(std::string& value)
{
    std::cout << __FUNCTION__ << " is not supported for " << mCmdName << std::endl;
    return ERROR;
}

Response AtCommand::execCmd(std::string& value, std::string& response)
{
    std::cout << __FUNCTION__ << " is not supported for " << mCmdName << std::endl;
    return ERROR;
}

void AtCommand::loadConfig()
{
    std::string config_path = getenv("HOME");
    config_path += "/.modem_emulator";

    std::ifstream config(config_path.c_str());
    if (config.good()) {
        std::cout << "Loading previous configuration from file" << std::endl;
        config >> mState;
    }
}

const AtCommandsState& AtCommand::getState() { return mState; }
