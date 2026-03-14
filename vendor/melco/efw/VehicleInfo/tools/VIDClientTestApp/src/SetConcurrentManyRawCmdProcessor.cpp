/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetConcurrentManyRawCmdProcessor.h"
#include "CmdLineProcessor.h"

#include <chrono>
#include <limits>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace vidclienttestapp {

SetConcurrentManyRawCmdProcessor::SetConcurrentManyRawCmdProcessor(
    std::shared_ptr<VIDClient> inVIDClient)
    : mVIDClient(inVIDClient)
{
}

void SetConcurrentManyRawCmdProcessor::RunCmd(std::vector<std::string>& inCmdFields)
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

    // Convert input values from string to numeric data and
    // create the map Name-Value with parameters to send
    mParametersVector.clear();
    const size_t startVal = 1;
    mParametersVector =
        mVIDClient->valuesFromStrToMultiNameIntPair(inCmdFields, startVal, inCmdFields.size() - 1);

    mStartSetting = false;
    mThreadCounter = 0;
    mSetParamResponses.clear();
    mThreadPool.clear();
    printData();
    // launch threads to set the parameters
    size_t idx = 0;
    for (auto item : mParametersVector) {
        mThreadPool.push_back(
            std::thread(&SetConcurrentManyRawCmdProcessor::setParamThreadMany, this, idx));
        idx += 1;
    }
    mStartSetting = true;
    printf("%d threads started...\n", (int)mParametersVector.size());
    while (mThreadCounter.load() != (int)mParametersVector.size()) {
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

bool SetConcurrentManyRawCmdProcessor::ValidateParameters(
    const std::vector<std::string>& inCmdFields) const
{
    // Verify quantity of command's fields
    if (inCmdFields.size() < 5) {
        printf("SetConcurrentManyRawCmdProcessor validation error: a parameter value is missed\n");
        return false;
    }

    // Verify parameter name
    bool notName = mVIDClient->verifyIntValues(inCmdFields[1]) ||
                   mVIDClient->verifyInt32Value(inCmdFields[1]) ||
                   mVIDClient->verifyInt64Value(inCmdFields[1]) ||
                   mVIDClient->verifyFloatValue(inCmdFields[1]) ||
                   mVIDClient->verifyIntValues(inCmdFields[2]) ||
                   mVIDClient->verifyInt32Value(inCmdFields[2]) ||
                   mVIDClient->verifyInt64Value(inCmdFields[2]) ||
                   mVIDClient->verifyFloatValue(inCmdFields[2]) ||
                   mVIDClient->verifyIntValues(inCmdFields[3]) ||
                   mVIDClient->verifyInt32Value(inCmdFields[3]) ||
                   mVIDClient->verifyInt64Value(inCmdFields[3]) ||
                   mVIDClient->verifyFloatValue(inCmdFields[3]);
    if (notName) {
        printf("SetConcurrentManyRawCmdProcessor validation error: Incorrect parameter name. Try "
               "again.\n");
        return false;
    }

    // Verify parameter value
    if (!mVIDClient->verifyIntValues(inCmdFields[4])) {
        printf("SetConcurrentManyRawCmdProcessor validation error: Incorrect parameter value. Try "
               "again.\n");
        return false;
    }

    return true;
}

void SetConcurrentManyRawCmdProcessor::requestParametersAgain(
    std::vector<std::string>& inCmdFields) const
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

void SetConcurrentManyRawCmdProcessor::setParamThreadMany(size_t inParIdx)
{
    while (!mStartSetting.load()) {
        std::this_thread::sleep_for(std::chrono::milliseconds(1));
    }

    mUseParam.lock();
    std::vector<uint8_t> paramValues = mParametersVector[inParIdx].second;
    std::string channelName = mParametersVector[inParIdx].first[0];
    std::string frameName = mParametersVector[inParIdx].first[1];
    std::string signalName = mParametersVector[inParIdx].first[2];
    mUseParam.unlock();
    vidcommon::SetResponseStatus res =
        mVIDClient->setRaw(channelName, frameName, signalName, paramValues);
    mWriteResponse.lock();
    mSetParamResponses.push_back(res);
    mThreadCounter++;
    mWriteResponse.unlock();
}

void SetConcurrentManyRawCmdProcessor::printData() const
{
    printf("ECHO: Parameters to set:\n");
    for (auto item : mParametersVector) {
        printf("Channel: %s Frame: %s Signal: %s     ", item.first[0].c_str(),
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
