/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DataValidator.h"

#include <SignalNameConverter.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

void DataValidator::setFrameInvalid(const CyclicDataFrame& frame)
{
    setFrameNewValidOrInvalidFlag(frame, false);
}

void DataValidator::setFrameValid(const CyclicDataFrame& frame)
{
    setFrameNewValidOrInvalidFlag(frame, true);
}

bool DataValidator::isParamValid(const std::string& param) const
{
    std::unique_lock<std::mutex> lock(mLock);

    auto findResult = mParamsValid.find(param);
    bool paramValid = (findResult != std::end(mParamsValid)) ? findResult->second : false;

    return paramValid;
}

void DataValidator::updateInformation(const CyclicDataFrame& frame, bool validFlag)
{
    // update frame information
    mFramesValid[frame.mName] = validFlag;

    // update params information
    for (const FrameParamConfig& el : frame.mParameters) {
        const auto signalName{common::SignalNameConverter::assembleFullName(frame.mChannelName,
                                                                            frame.mName, el.mName)};
        mParamsValid[signalName] = validFlag;
    }
}

void DataValidator::setFrameNewValidOrInvalidFlag(const CyclicDataFrame& frame, bool validFlag)
{
    std::unique_lock<std::mutex> lock(mLock);

    auto findFrameResult = mFramesValid.find(frame.mName);
    if (findFrameResult != std::end(mFramesValid)) {
        // section: update exists
        if (findFrameResult->second != validFlag) {
            // data has been changed --> update.
            updateInformation(frame, validFlag);
        }
    }
    else {
        // section: set new values
        updateInformation(frame, validFlag);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
