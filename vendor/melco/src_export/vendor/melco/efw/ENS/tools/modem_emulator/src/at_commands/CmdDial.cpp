/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdDial.h"
#include <stdexcept>

CmdDial::CmdDial()
    : AtCommand("D", "ATD - Dial data call command")
{
}

Response CmdDial::execCmd(std::string& value, std::string& response)
{
    std::string number = "*99***";
    Response ret = CONNECT;
    int pdp_num = -1;
    int index = 0;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    if (value.compare(0, number.length(), number) != 0) {
        std::cout << "Incorrect number:" << std::endl;
        return ERROR;
    }

    index += number.length();

    try {
        pdp_num = std::stoi(value.substr(index, 2));
        std::cout << "PDP num: " << pdp_num << std::endl;
    }
    catch (const std::invalid_argument& ia) {
    }

    if (pdp_num < 1 || pdp_num > 10) {
        std::cout << "Incorrect PDP number, shall be from 1 to 10 " << std::endl;
        return ERROR;
    }

    if (mState.pdp_contexts[pdp_num - 1].is_set == false) {
        std::cout << "PDP context " << pdp_num << " is not set" << std::endl;
        return ERROR;
    }

    if (mState.response_code_level > 0) {
        ret = CONNECT_115200;
    }

    return ret;
}
