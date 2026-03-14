/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetConcurrentOneRawCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <chrono>
#include <limits>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetConcurrentOneRawCmdProcessor::SetConcurrentOneRawCmdProcessor(
    std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetConcurrentOneRawCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
{
    if (!ValidateParameters(inCmdFields)) {
        printf("SetConcurrentOneRawCmdProcessor: Parameters are not valid. Requesting again.\n");
        requestParametersAgain(inCmdFields);
        if (!ValidateParameters(inCmdFields)) {
            printf("SetConcurrentOneRawCmdProcessor: Parameters are not valid again. Finishing the "
                   "command...\n");
            return;
        }
    }

    int timesToSend = std::stoi(inCmdFields[1]);
    mChannelName = inCmdFields[2];
    mFrameName = inCmdFields[3];
    mSignalName = inCmdFields[4];

    // Convert input values from string to numeric data
    mParamValues.clear();
    const size_t startVal = 5;
    mParamValues = mVIDClient->valuesFromStrToInt(inCmdFields, startVal, inCmdFields.size() - 1);

    mStartSetting = false;
    mThreadCounter = 0;
    mSetParamResponses.clear();
    mThreadPool.clear();
    // launch threads to set the parameter
    for (int i = 0; i < timesToSend; i++) {
        mThreadPool.push_back(
            std::thread(&SetConcurrentOneRawCmdProcessor::setParamThreadOne, this));
    }
    mStartSetting = true;
    printf("%d threads started...\n", timesToSend);
    while (mThreadCounter.load() != timesToSend) {
        printf("Waiting while threads are finishing...\n");
        std::this_thread::sleep_for(std::chrono::milliseconds(100));
    }
    printf("Thread finished. Printing results:\n");
    for (auto res : mSetParamResponses) {
        std::string status = mVIDClient->setResponseStatusToString(res);
        printf("SetResponseStatus %s\n", status.c_str());
    }
    for (size_t i = 0; i < mThreadPool.size(); i++) {
        mThreadPool[i].join();
    }
    printf("Done.\n");
}

bool SetConcurrentOneRawCmdProcessor::ValidateParameters(
    const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 6) {
        printf("SetConcurrentOneRawCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify how many times the parameter is intended to set
    if (!mVIDClient->verifyInt32Value(inCmdFields[1])) {
        printf(
            "SetConcurrentOneRawCmdProcessor validation error: Incorrect frequensy, contains wrong "
            "symbols. Try again.\n");
        return false;
    }
    int times = std::stoi(inCmdFields[1]);
    if (times <= 0 || times > 50) {
        printf("SetConcurrentOneRawCmdProcessor validation error: Incorrect number of times to "
               "set. Should be between 1 and 50."
               "Try again.\n");
        return false;
    }

    // Verify parameter's value
    const size_t startVal = 5;
    if (!mVIDClient->verifyIntValues(inCmdFields, startVal, inCmdFields.size() - 1)) {
        printf("SetConcurrentOneRawCmdProcessor validation error: parameter's value is not "
               "numerical or too big\n");
        return false;
    }
    return true;
}

void SetConcurrentOneRawCmdProcessor::requestParametersAgain(
    std::vector<std::string>& inCmdFields) const
{
    inCmdFields.clear();
    inCmdFields.push_back(" ");  // the value does not matter
    std::vector<std::string> params;
    params = CmdLineProcessor::RequestAdditionalData(
        "Enter how many times you want to send the parameter");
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

void SetConcurrentOneRawCmdProcessor::setParamThreadOne()
{
    while (!mStartSetting.load()) {
        std::this_thread::sleep_for(std::chrono::milliseconds(1));
    }

    mUseParam.lock();
    std::string channelName = mChannelName;
    std::string frameName = mFrameName;
    std::string signalName = mSignalName;
    std::vector<uint8_t> paramValues = mParamValues;
    mUseParam.unlock();
    vidcommon::SetResponseStatus res =
        mVIDClient->setRaw(channelName, frameName, signalName, paramValues);
    mWriteResponse.lock();
    mSetParamResponses.push_back(res);
    mThreadCounter++;
    mWriteResponse.unlock();
}

}  // namespace vidclienttestapp
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
