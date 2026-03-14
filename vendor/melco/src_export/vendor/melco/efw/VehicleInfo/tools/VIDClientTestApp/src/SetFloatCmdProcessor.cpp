/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetFloatCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetFloatCmdProcessor::SetFloatCmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetFloatCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetFloatCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf(
                "SetFloatCmdProcessor: Parameters are not valid again. Finishing the command...\n");
            return;
        }
    }

    float numericValue = mVIDClient->valueFromStrToFloat(inCmdFields[4]);
    // Set parameter and print the result
    vidcommon::SetResponseStatus response =
        mVIDClient->setFloat(inCmdFields[1], inCmdFields[2], inCmdFields[3], numericValue);
    std::string status = mVIDClient->setResponseStatusToString(response);
    printf("SetResponseStatus %s\n", status.c_str());
}

bool SetFloatCmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 5) {
        printf("SetFloatCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify parameter's value
    if (!mVIDClient->verifyFloatValue(inCmdFields[4])) {
        printf("SetFloatCmdProcessor validation error: a parameter value is incorrect\n");
        return false;
    }
    return true;
}

void SetFloatCmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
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
    inCmdFields.push_back(params[0]);
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
