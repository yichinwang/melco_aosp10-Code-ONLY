/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdResultCodeSelection.h"
#include <stdexcept>

CmdResultCodeSelection::CmdResultCodeSelection()
    : AtCommand("X", "ATX - Result code selection and call progress monitoring control")
{
}

CmdResultCodeSelection::~CmdResultCodeSelection() {}

Response CmdResultCodeSelection::execCmd(std::string& value, std::string& response)
{
    Response ret = OK;
    int result_code_level = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        result_code_level = std::stoi(value.data());
    }
    catch (const std::invalid_argument& ia) {
    }

    if (result_code_level >= 0 && result_code_level <= 4) {
        mState.response_code_level = result_code_level;
    }
    else {
        std::cout << "incorrect value, shall from 0 to 4" << std::endl;
        ret = ERROR;
    }

    return ret;
}
