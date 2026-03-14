/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdHangUpCall.h"

CmdHangUpCall::CmdHangUpCall(std::string cmd_name, std::string cmd_desc)
    : AtCommand(cmd_name, cmd_desc)
{
}

CmdHangUpCall::~CmdHangUpCall() {}

Response CmdHangUpCall::execCmd(std::string& value, std::string& response)
{
    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    return NO_CARRIER;
}
