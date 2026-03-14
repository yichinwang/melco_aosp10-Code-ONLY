/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdGenericExecCommand.h"

CmdGenericExecCommand::CmdGenericExecCommand(std::string cmd_name,
                                             std::string cmd_desc,
                                             std::string return_data)
    : AtCommand(cmd_name, cmd_desc)
    , mReturnData(return_data)
{
}

Response CmdGenericExecCommand::execCmd(std::string& value, std::string& response)
{
    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    if (value.size() > 0) {
        return ERROR;
    }

    response = mReturnData;

    return OK;
}
