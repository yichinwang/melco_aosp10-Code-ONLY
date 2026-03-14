/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetIntCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetIntCmdProcessor::SetIntCmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetIntCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetIntCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf(
                "SetIntCmdProcessor: Parameters are not valid again. Finishing the command...\n");
            return;
        }
    }

    int32_t numericValue = mVIDClient->valueFromStrToInt32(inCmdFields[4]);
    // Set parameter and print the result
    vidcommon::SetResponseStatus response =
        mVIDClient->setInt(inCmdFields[1], inCmdFields[2], inCmdFields[3], numericValue);
    std::string status = mVIDClient->setResponseStatusToString(response);
    printf("SetResponseStatus %s\n", status.c_str());
}

bool SetIntCmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 5) {
        printf("SetIntCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify parameter's value
    if (!mVIDClient->verifyInt32Value(inCmdFields[4])) {
        printf("SetIntCmdProcessor validation error: a parameter value is incorrect\n");
        return false;
    }
    return true;
}

void SetIntCmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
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
