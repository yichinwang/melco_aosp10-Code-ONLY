/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdResponseFormat.h"
#include <stdexcept>

CmdResponseFormat::CmdResponseFormat()
    : AtCommand(
          "V",
          "ATV - DCE response format command. The setting of this parameter determines the contents"
          " of the header and trailer transmitted with result codes and information responses")
{
}

Response CmdResponseFormat::execCmd(std::string& value, std::string& response)
{
    Response ret = OK;
    int format_value = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        format_value = std::stoi(value);
    }
    catch (const std::invalid_argument& ia) {
    }

    if (format_value == 0) {
        mState.text_responses = false;
    }
    else if (format_value == 1) {
        mState.text_responses = true;
    }
    else {
        std::cout << "incorrect value, shall be 0 or 1" << std::endl;
        ret = ERROR;
    }

    return ret;
}
