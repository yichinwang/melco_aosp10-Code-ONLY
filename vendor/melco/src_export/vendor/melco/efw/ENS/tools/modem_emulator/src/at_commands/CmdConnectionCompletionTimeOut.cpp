/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdConnectionCompletionTimeOut.h"
#include <stdexcept>

CmdConnectionCompletionTimeOut::CmdConnectionCompletionTimeOut()
    : AtCommand("S7", "ATS7 - Number of seconds to establish end to end connection")
{
}

CmdConnectionCompletionTimeOut::~CmdConnectionCompletionTimeOut() {}

Response CmdConnectionCompletionTimeOut::setCmd(std::string& value)
{
    int seconds = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    // just check input parameter
    try {
        seconds = std::stoi(value.data());
    }
    catch (const std::invalid_argument& ia) {
    }

    if (seconds < 1 || seconds > 255) {
        std::cout << "incorrect value, shall be from 1 to 255" << std::endl;
        return ERROR;
    }

    return OK;
}
