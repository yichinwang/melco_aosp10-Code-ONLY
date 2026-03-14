/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdResultCode.h"
#include <stdexcept>

CmdResultCode::CmdResultCode()
    : AtCommand("Q",
                "ATQ - Result code suppression command. The setting of this parameter determines "
                "whether or not the DCE transmits result codes to the DTE")
{
}

Response CmdResultCode::execCmd(std::string& value, std::string& response)
{
    Response ret = OK;
    int result_code_value = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        result_code_value = std::stoi(value.data());
    }
    catch (const std::invalid_argument& ia) {
    }

    if (result_code_value == 0) {
        mState.send_responses = true;
    }
    else if (result_code_value == 1) {
        mState.send_responses = false;
    }
    else {
        std::cout << "incorrect value, shall be 0 or 1" << std::endl;
        ret = ERROR;
    }

    return ret;
}
