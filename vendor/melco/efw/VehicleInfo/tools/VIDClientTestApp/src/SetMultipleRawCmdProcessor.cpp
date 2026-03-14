/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetMultipleRawCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <chrono>
#include <stdio.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetMultipleRawCmdProcessor::SetMultipleRawCmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetMultipleRawCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetMultipleRawCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf("SetMultipleRawCmdProcessor: Parameters are not valid again. Finishing the "
                   "command...\n");
            return;
        }
    }

    int interval = std::stoi(inCmdFields[1]);

    // Convert input values from string to numeric data and
    // create the map Name-Value with parameters to send
    std::map<std::vector<std::string>, std::vector<uint8_t>> parametersMap;
    const size_t startVal = 2;
    parametersMap =
        mVIDClient->valuesFromStrToMultiNameIntMap(inCmdFields, startVal, inCmdFields.size() - 1);

    printData(parametersMap);

    // Set parameters and print the result
    std::vector<vidcommon::SetResponseStatus> responses;
    for (auto item : parametersMap) {
        vidcommon::SetResponseStatus response =
            mVIDClient->setRaw(item.first[0], item.first[1], item.first[2], item.second);
        responses.push_back(response);
        std::this_thread::sleep_for(std::chrono::milliseconds(interval));
    }
    for (auto res : responses) {
        std::string status = mVIDClient->setResponseStatusToString(res);
        printf("SetResponseStatus %s\n", status.c_str());
    }
}

bool SetMultipleRawCmdProcessor::ValidateParameters(
    const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 6) {
        printf("SetMultipleRawCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify time interval
    if (!mVIDClient->verifyInt32Value(inCmdFields[1])) {
        printf("SetMultipleRawCmdProcessor validation error: Incorrect time interval, contains "
               "wrong symbols. Try again.\n");
        return false;
    }

    // Verify parameter name
    bool notName = mVIDClient->verifyIntValues(inCmdFields[2]) ||
                   mVIDClient->verifyInt32Value(inCmdFields[2]) ||
                   mVIDClient->verifyInt64Value(inCmdFields[2]) ||
                   mVIDClient->verifyFloatValue(inCmdFields[2]) ||
                   mVIDClient->verifyIntValues(inCmdFields[3]) ||
                   mVIDClient->verifyInt32Value(inCmdFields[3]) ||
                   mVIDClient->verifyInt64Value(inCmdFields[3]) ||
                   mVIDClient->verifyFloatValue(inCmdFields[3]) ||
                   mVIDClient->verifyIntValues(inCmdFields[4]) ||
                   mVIDClient->verifyInt32Value(inCmdFields[4]) ||
                   mVIDClient->verifyInt64Value(inCmdFields[4]) ||
                   mVIDClient->verifyFloatValue(inCmdFields[4]);
    if (notName) {
        printf(
            "SetMultipleRawCmdProcessor validation error: Incorrect parameter name. Try again.\n");
        return false;
    }

    // Verify parameter value
    if (!mVIDClient->verifyIntValues(inCmdFields[5])) {
        printf(
            "SetMultipleRawCmdProcessor validation error: Incorrect parameter value. Try again.\n");
        return false;
    }

    return true;
}

void SetMultipleRawCmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
{
    inCmdFields.clear();
    inCmdFields.push_back(" ");  // the value does not matter
    std::vector<std::string> params;
    params =
        CmdLineProcessor::RequestAdditionalData("enter total number of parameters you want to set");
    if (!mVIDClient->verifyIntValues(params[0])) {
        return;
    }
    int totalParamNum = std::stoi(params[0]);
    params = CmdLineProcessor::RequestAdditionalData(
        "enter time interval (in milliseconds) between parameters");
    inCmdFields.push_back(params[0]);
    for (int i = 0; i < totalParamNum; i++) {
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
}

void SetMultipleRawCmdProcessor::printData(
    std::map<std::vector<std::string>, std::vector<uint8_t>> parametersMap) const
{
    printf("ECHO: Parameters to set:\n");
    for (auto item : parametersMap) {
        printf("Channel: %s  Frame: %s  Signal: %s      ", item.first[0].c_str(),
               item.first[1].c_str(), item.first[2].c_str());
        for (auto val : item.second) {
            printf("%d ", val);
        }
        printf("\n");
    }
    printf("Setting....\n");
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
