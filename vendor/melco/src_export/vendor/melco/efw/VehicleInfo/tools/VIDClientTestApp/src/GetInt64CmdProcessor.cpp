/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetInt64CmdProcessor.h"
#include "CmdLineProcessor.h"

#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

GetInt64CmdProcessor::GetInt64CmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void GetInt64CmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("GetInt64CmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf(
                "GetInt64CmdProcessor: Parameters are not valid again. Finishing the command...\n");
            return;
        }
    }

    // Get parameter and print the result
    int64_t numericValue{};
    vidcommon::GetResponseStatus response =
        mVIDClient->getInt64(inCmdFields[1], inCmdFields[2], inCmdFields[3], numericValue);
    std::string status = mVIDClient->getResponseStatusToString(response);
    printf("GetResponseStatus %s\n", status.c_str());
    printf("Integer Value (64 bit): %jd\n", numericValue);
}

bool GetInt64CmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    const size_t minElementsNum{4};
    return inCmdFields.size() >= minElementsNum;
}

void GetInt64CmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
{
    inCmdFields.clear();
    inCmdFields.push_back(" ");  // the value does not matter
    std::vector<std::string> params;
    params = CmdLineProcessor::RequestAdditionalData("enter channel name");
    inCmdFields.push_back(params[0]);
    params = CmdLineProcessor::RequestAdditionalData("enter frame name");
    inCmdFields.push_back(params[0]);
    params = CmdLineProcessor::RequestAdditionalData("enter signal name");
    inCmdFields.push_back(params[0]);
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
