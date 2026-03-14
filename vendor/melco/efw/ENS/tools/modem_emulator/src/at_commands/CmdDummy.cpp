/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdDummy.h"
#include <algorithm>
#include <stdexcept>

CmdDummy::CmdDummy(std::string cmd_name, std::string cmd_desc, std::vector<int>& vect)
    : AtCommand(cmd_name, cmd_desc)
    , mAllowedParams(vect)
{
}

CmdDummy::~CmdDummy() {}

Response CmdDummy::execCmd(std::string& value, std::string& response)
{
    Response res;
    int input_param = -1;

    if (value.size() > 1) {
        res = ERROR;
    }

    try {
        input_param = std::stoi(value);
        std::cout << "Dummy input parameter: " << input_param << std::endl;
    }
    catch (const std::invalid_argument& ia) {
    }

    if (std::find(mAllowedParams.begin(), mAllowedParams.end(), input_param) !=
        mAllowedParams.end()) {
        res = OK;
    }
    else {
        res = ERROR;
    }

    return res;
}
