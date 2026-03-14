/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdEcho.h"
#include <stdexcept>

CmdEcho::CmdEcho()
    : AtCommand("E",
                "ATE - Echo command. The setting of this parameter determines whether or not the "
                "DCE echoes characters received from the DTE")
{
}

Response CmdEcho::execCmd(std::string& value, std::string& response)
{
    Response ret = OK;
    int echo_value = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        echo_value = std::stoi(value);
    }
    catch (const std::invalid_argument& ia) {
    }

    if (echo_value == 0) {
        mState.echo = false;
    }
    else if (echo_value == 1) {
        mState.echo = true;
    }
    else {
        std::cout << "incorrect value, shall be 0 or 1" << std::endl;
        ret = ERROR;
    }

    return ret;
}
