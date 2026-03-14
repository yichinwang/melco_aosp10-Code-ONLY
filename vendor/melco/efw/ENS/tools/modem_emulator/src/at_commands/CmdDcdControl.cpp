/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdDcdControl.h"
#include <stdexcept>

CmdDcdControl::CmdDcdControl()
    : AtCommand("&C", "AT&C - DCD control command")
{
}

CmdDcdControl::~CmdDcdControl() {}

Response CmdDcdControl::execCmd(std::string& value, std::string& response)
{
    int always_on = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        always_on = std::stoi(value.data());
    }
    catch (const std::invalid_argument& ia) {
    }

    if (always_on < 0 || always_on > 1) {
        std::cout << "incorrect value, shall be 0 or 1" << std::endl;
        return ERROR;
    }

    mState.dcd_always_on = always_on;

    return OK;
}
