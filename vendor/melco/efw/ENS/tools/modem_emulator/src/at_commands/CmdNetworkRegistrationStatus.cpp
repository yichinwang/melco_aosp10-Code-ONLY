/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdNetworkRegistrationStatus.h"
#include <stdexcept>

CmdNetworkRegistrationStatus::CmdNetworkRegistrationStatus()
    : AtCommand("+CGREG", "+CGREG - GPRS network registration status command")
{
}

Response CmdNetworkRegistrationStatus::setCmd(std::string& value)
{
    Response ret = OK;
    int unsolicited_indication = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        unsolicited_indication = std::stoi(value.data());
    }
    catch (const std::invalid_argument& ia) {
    }

    if (unsolicited_indication < 0 || unsolicited_indication > 1) {
        std::cout << "incorrect value, shall be 0 or 1" << std::endl;
        ret = ERROR;
    }
    else {
        mState.unsolicited_indication = unsolicited_indication;
    }

    return ret;
}

Response CmdNetworkRegistrationStatus::getCmd(std::string& value)
{
    Response ret = OK;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    value = "+CGREG: " + std::to_string(mState.unsolicited_indication) + "," +
            std::to_string(mState.network_registration_status);

    return ret;
}
