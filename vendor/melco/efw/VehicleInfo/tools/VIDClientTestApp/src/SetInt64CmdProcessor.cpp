/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetInt64CmdProcessor.h"
#include "CmdLineProcessor.h"

#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetInt64CmdProcessor::SetInt64CmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetInt64CmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetInt64CmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf(
                "SetInt64CmdProcessor: Parameters are not valid again. Finishing the command...\n");
            return;
        }
    }

    int64_t numericValue = mVIDClient->valueFromStrToInt64(inCmdFields[4]);
    // Set parameter and print the result
    vidcommon::SetResponseStatus response =
        mVIDClient->setInt64(inCmdFields[1], inCmdFields[2], inCmdFields[3], numericValue);
    std::string status = mVIDClient->setResponseStatusToString(response);
    printf("SetResponseStatus %s\n", status.c_str());
}

bool SetInt64CmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    const auto minFieldsNum{5};
    const auto fieldsNum{inCmdFields.size()};

    if (fieldsNum < minFieldsNum) {
        printf("SetInt64CmdProcessor validation error: minimum number of command fields: %d, "
               "provided: %lu\n",
               minFieldsNum, fieldsNum);
        return false;
    }

    if (!mVIDClient->verifyInt64Value(inCmdFields[4])) {
        printf("SetInt64CmdProcessor validation error: a parameter value is incorrect\n");
        return false;
    }

    return true;
}

void SetInt64CmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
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
