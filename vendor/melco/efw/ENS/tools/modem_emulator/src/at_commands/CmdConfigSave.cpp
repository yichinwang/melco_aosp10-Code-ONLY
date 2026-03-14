/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdConfigSave.h"
#include <fstream>

CmdConfigSave::CmdConfigSave()
    : AtCommand("&W", "AT&W - Save current settings into non volatile memory ")
{
}

CmdConfigSave::~CmdConfigSave() {}

Response CmdConfigSave::execCmd(std::string& value, std::string& response)
{
    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    std::string config_path = getenv("HOME");
    config_path += "/.modem_emulator";

    // Store current configuration to file
    std::ofstream config(config_path.c_str(), std::ofstream::out | std::ofstream::trunc);
    config << mState;

    return OK;
}
