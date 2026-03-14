/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UnsubscribeInt64CmdProcessor.h"
#include "CmdLineProcessor.h"

#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

UnsubscribeInt64CmdProcessor::UnsubscribeInt64CmdProcessor(std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void UnsubscribeInt64CmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("UnsubscribeInt64CmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf("UnsubscribeInt64CmdProcessor: Parameters are not valid again. Finishing the "
                   "command...\n");
            return;
        }
    }

    vidcommon::SubscriptionResponseStatus response =
        mVIDClient->unsubscribeInt64(inCmdFields[1], inCmdFields[2], inCmdFields[3]);
    std::string status = mVIDClient->subscriptionResponseStatusToString(response);
    printf("SubscriptionResponseStatus %s\n", status.c_str());
}

bool UnsubscribeInt64CmdProcessor::ValidateParameters(
    const std::vector<std::string>& inCmdFields) const
{
    const size_t minElementsNum{4};
    return inCmdFields.size() >= minElementsNum;
}

void UnsubscribeInt64CmdProcessor::requestParametersAgain(
    std::vector<std::string>& inCmdFields) const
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
