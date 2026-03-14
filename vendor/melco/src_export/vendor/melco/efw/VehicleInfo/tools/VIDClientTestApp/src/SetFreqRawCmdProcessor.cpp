/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetFreqRawCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <chrono>
#include <limits>
#include <stdio.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetFreqRawCmdProcessor::SetFreqRawCmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetFreqRawCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetFreqRawCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf("SetFreqRawCmdProcessor: Parameters are not valid again. Finishing the "
                   "command...\n");
            return;
        }
    }

    int freq = std::stoi(inCmdFields[1]);
    int freqMS = 1000 / freq;

    // Convert input values from string to numeric data
    const size_t startVal = 5;
    std::vector<uint8_t> numericValues =
        mVIDClient->valuesFromStrToInt(inCmdFields, startVal, inCmdFields.size() - 1);

    // Send parameters and print the result
    std::vector<vidcommon::SetResponseStatus> responses;
    for (int i = 0; i < freq; i++) {
        vidcommon::SetResponseStatus res =
            mVIDClient->setRaw(inCmdFields[2], inCmdFields[3], inCmdFields[4], numericValues);
        responses.push_back(res);
        std::this_thread::sleep_for(std::chrono::milliseconds(freqMS));
    }
    for (auto res : responses) {
        std::string status = mVIDClient->setResponseStatusToString(res);
        printf("SetResponseStatus %s\n", status.c_str());
    }
}

bool SetFreqRawCmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 6) {
        printf("SetFreqRawCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify frequency of parameter's setting
    if (!mVIDClient->verifyInt32Value(inCmdFields[1])) {
        printf("SetFreqRawCmdProcessor validation error: Incorrect frequensy, contains wrong "
               "symbols. Try again.\n");
        return false;
    }
    int freq = std::stoi(inCmdFields[1]);
    if (freq <= 0) {
        printf("SetFreqRawCmdProcessor validation error: Incorrect frequensy. Should be positive. "
               "Try again.\n");
        return false;
    }

    // Verify parameter's value
    const size_t startVal = 5;
    if (!mVIDClient->verifyIntValues(inCmdFields, startVal, inCmdFields.size() - 1)) {
        printf("SetFreqRawCmdProcessor validation error: parameter's value is not numerical or too "
               "big\n");
        return false;
    }
    return true;
}

void SetFreqRawCmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
{
    inCmdFields.clear();
    inCmdFields.push_back(" ");  // the value does not matter
    std::vector<std::string> params;
    params = CmdLineProcessor::RequestAdditionalData(
        "enter freqensy of parameter setting (times per second)");
    inCmdFields.push_back(params[0]);
    params = CmdLineProcessor::RequestAdditionalData("enter Channel name");
    inCmdFields.push_back(params[0]);
    params = CmdLineProcessor::RequestAdditionalData("enter Frame name");
    inCmdFields.push_back(params[0]);
    params = CmdLineProcessor::RequestAdditionalData("enter Signal name");
    inCmdFields.push_back(params[0]);
    params = CmdLineProcessor::RequestAdditionalData("enter param value");
    for (auto value : params) {
        inCmdFields.push_back(value);
    }
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
