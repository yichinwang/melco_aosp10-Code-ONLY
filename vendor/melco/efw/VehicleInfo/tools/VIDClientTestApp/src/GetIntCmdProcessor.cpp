/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetIntCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

GetIntCmdProcessor::GetIntCmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void GetIntCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("GetIntCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf(
                "GetIntCmdProcessor: Parameters are not valid again. Finishing the command...\n");
            return;
        }
    }

    // Get parameter and print the result
    int32_t numericValue = 0;
    vidcommon::GetResponseStatus response =
        mVIDClient->getInt(inCmdFields[1], inCmdFields[2], inCmdFields[3], numericValue);
    std::string status = mVIDClient->getResponseStatusToString(response);
    printf("GetResponseStatus %s\n", status.c_str());
    printf("Integer Value: %d\n", numericValue);
}

bool GetIntCmdProcessor::ValidateParameters(const std::vector<std::string>& inCmdFields) const
{
    bool valid = true;
    const size_t minElementsNum = 4;

    // Verify quantity of command's fields
    if (inCmdFields.size() < minElementsNum) {
        valid = false;
    }

    return valid;
}

void GetIntCmdProcessor::requestParametersAgain(std::vector<std::string>& inCmdFields) const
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
