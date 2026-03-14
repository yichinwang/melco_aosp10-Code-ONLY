/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdConfigReset.h"

CmdConfigReset::CmdConfigReset(std::string cmd_name, std::string cmd_desc)
    : AtCommand(cmd_name, cmd_desc)
{
}

Response CmdConfigReset::execCmd(std::string& value, std::string& response)
{
    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    if (value.size() > 0) {
        return ERROR;
    }

    mState.echo = true;
    mState.send_responses = true;
    mState.text_responses = true;
    mState.unsolicited_indication = 0;
    mState.network_registration_status = 0;
    mState.dcd_always_on = false;

    for (auto& cntx : mState.pdp_contexts) {
        cntx.is_set = false;
        cntx.apn = "\"\"";
    }

    return OK;
}
