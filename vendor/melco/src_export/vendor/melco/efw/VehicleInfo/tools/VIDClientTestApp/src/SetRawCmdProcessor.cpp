/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetRawCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <limits>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetRawCmdProcessor::SetRawCmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetRawCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetRawCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf(
                "SetRawCmdProcessor: Parameters are not valid again. Finishing the command...\n");
            return;
        }
    }

    // Convert input values from string to numeric data
    const size_t startVal = 4;
    std::vector<uint8_t> numericValues =
        mVIDClient->valuesFromStrToInt(inCmdFields, startVal, inCmdFields.size() - 1);
    // Set parameter and print the result
    vidcommon::SetResponseStatus response =
        mVIDClient->setRaw(inCmdFields[1], inCmdFields[2], inCmdFields[3], numericValues);
    std::string status = mVIDClient->setResponseStatusToString(response);
    printf("SetResponseStatus %s\n", status.c_str());
}

bool SetRawCmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 5) {
        printf("SetRawCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify parameter's value
    const size_t startVal = 4;
    if (!mVIDClient->verifyIntValues(inCmdFields, startVal, inCmdFields.size() - 1)) {
        printf(
            "SetRawCmdProcessor validation error: parameter's value is not numerical or too big\n");
        return false;
    }
    return true;
}

void SetRawCmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
{
    inCmdFields.clear();
    inCmdFields.push_back(" ");  // the value does not matter
    std::vector<std::string> params;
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
