/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CmdDefinePdpContext.h"
#include <cstring>
#include <stdexcept>
#include <vector>

CmdDefinePdpContext::CmdDefinePdpContext()
    : AtCommand("+CGDCONT", "+CGDCONT - Define PDP Context command")
{
}

Response CmdDefinePdpContext::setCmd(std::string& value)
{
    int pdp_num = -1;
    unsigned int index = 0;
    std::string pdp_type = "\"IP\"";
    std::string pdp_addr = "\"0.0.0.0\"";
    std::string apn = "\"\"";
    int pos1 = 0, pos2 = 0;
    int h_comp = -1, d_comp = -1;

    std::cout << "AT" << getCmdName() << value << " command received" << std::endl;

    try {
        pdp_num = std::stoi(value);
        std::cout << "PDP num: " << pdp_num << std::endl;
    }
    catch (const std::invalid_argument& ia) {
    }

    if (pdp_num < 1 || pdp_num > 10) {
        std::cout << "Incorrect PDP number, shall be from 1 to 10 " << std::endl;
        return ERROR;
    }

    index = (pdp_num == 10) ? 2 : 1;

    if (value[index++] != ',') {
        std::cout << "Comma delimiter is expected " << std::endl;
        return ERROR;
    }

    if (value.compare(index, pdp_type.length(), pdp_type) != 0) {
        std::cout << "Incorrect PDP type, only IP is supported " << std::endl;
        return ERROR;
    }
    index += pdp_type.length();

    if (index >= value.length()) {
        mState.pdp_contexts[pdp_num - 1].is_set = true;
        mState.pdp_contexts[pdp_num - 1].cid = pdp_num;
        return OK;
    }

    if (value[index++] != ',') {
        std::cout << "Comma delimiter is expected " << std::endl;
        return ERROR;
    }

    pos1 = value.find("\"", index);
    pos2 = value.find("\"", pos1 + 1);

    if (pos1 >= 0 && pos2 >= 1 && pos2 > pos1) {
        if (pos2 > (pos1 + 1)) {
            // not empty string
            apn = value.substr(pos1, pos2 - pos1 + 1);
        }
    }
    else {
        std::cout << "Incorrect APN value " << std::endl;
        return ERROR;
    }

    index += (pos2 - pos1 + 1);

    std::cout << "1index " << index << " value.length() " << value.length() << std::endl;

    if (index >= value.length()) {
        mState.pdp_contexts[pdp_num - 1].is_set = true;
        mState.pdp_contexts[pdp_num - 1].cid = pdp_num;
        mState.pdp_contexts[pdp_num - 1].apn = apn;
        return OK;
    }

    if (value[index++] != ',') {
        std::cout << "Comma delimiter is expected " << std::endl;
        return ERROR;
    }

    if (value.compare(index, pdp_addr.length(), pdp_addr) != 0) {
        std::cout << "Incorrect PDP address, only \"0.0.0.0\" is supported " << std::endl;
        return ERROR;
    }
    index += pdp_addr.length();

    if (index >= value.length()) {
        mState.pdp_contexts[pdp_num - 1].is_set = true;
        mState.pdp_contexts[pdp_num - 1].cid = pdp_num;
        mState.pdp_contexts[pdp_num - 1].apn = apn;
        return OK;
    }

    if (value[index++] != ',') {
        std::cout << "Comma delimiter is expected " << std::endl;
        return ERROR;
    }

    try {
        d_comp = std::stoi(value.substr(index, 1));
    }
    catch (const std::invalid_argument& ia) {
    }

    if (d_comp != 0) {
        std::cout << "Incorrect d_comp value, only zero is supported " << std::endl;
        return ERROR;
    }

    index++;

    if (index >= value.length()) {
        mState.pdp_contexts[pdp_num - 1].is_set = true;
        mState.pdp_contexts[pdp_num - 1].cid = pdp_num;
        mState.pdp_contexts[pdp_num - 1].apn = apn;
        return OK;
    }

    if (value[index++] != ',') {
        std::cout << "Comma delimiter is expected " << std::endl;
        return ERROR;
    }

    try {
        h_comp = std::stoi(value.substr(index, 1));
    }
    catch (const std::invalid_argument& ia) {
    }

    if (h_comp != 0) {
        std::cout << "Incorrect h_comp value, only zero is supported " << std::endl;
        return ERROR;
    }

    index++;

    if (index != value.length()) {
        std::cout << "Command is longer that expected. " << std::endl;
        return ERROR;
    }

    mState.pdp_contexts[pdp_num - 1].is_set = true;
    mState.pdp_contexts[pdp_num - 1].cid = pdp_num;
    mState.pdp_contexts[pdp_num - 1].apn = apn;

    return OK;
}

Response CmdDefinePdpContext::getCmd(std::string& value)
{
    Response ret = OK;
    std::string cmd = "AT+CGDCONT:";

    for (auto pdp : mState.pdp_contexts) {
        if (pdp.is_set) {
            value += cmd + std::to_string(pdp.cid) + "," + pdp.pdp_type + "," + pdp.apn + ",\"" +
                     pdp.pdp_address + "\"," + std::to_string(pdp.d_comp) + "," +
                     std::to_string(pdp.h_comp) + "\r\n";
        }
    }

    return ret;
}
