/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdAutoAnswer.h"
#include <stdexcept>

CmdAutoAnswer::CmdAutoAnswer()
    : AtCommand("S0", "ATS0 - Enables/Disables automatic answering")
{
}

CmdAutoAnswer::~CmdAutoAnswer() {}

Response CmdAutoAnswer::setCmd(std::string& value)
{
    int enable = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        enable = std::stoi(value.data());
    }
    catch (const std::invalid_argument& ia) {
    }

    if (enable < 0 || enable > 1) {
        std::cout << "incorrect value, shall be 0 or 1" << std::endl;
        return ERROR;
    }

    return OK;
}
