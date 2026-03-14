/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicSignalConfigProvider.h"

#include "ICyclicConfigProvider.h"

#include <SignalNameConverter.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

/**
 * @brief CyclicSignalConfigProvider class provide convenient CyclicDataFrame config
 */
CyclicSignalConfigProvider::CyclicSignalConfigProvider(ICyclicConfigProvider& cyclicConfigProvider)
    : mCyclicConfigProvider{cyclicConfigProvider}
{
}

auto CyclicSignalConfigProvider::load() -> bool
{
    mConfig.clear();

    auto config = mCyclicConfigProvider.getCyclicConfig();
    for (const CyclicDataFrame& frame :  config.mFrames) {
        for (const FrameParamConfig& param : frame.mParameters) {
            const auto signalName{common::SignalNameConverter::assembleFullName(
                frame.mChannelName, frame.mName, param.mName)};
            mConfig.emplace(signalName, param);
        }
    }

    return true;
}

/**
 * @brief getCyclicSignalConfig() method provide convenient CyclicDataFrame config
 *
 * @return unordered_map witch contains frame name as Key and frame
 * itself as data
 */
auto CyclicSignalConfigProvider::getCyclicSignalConfig() const
    -> const std::unordered_map<std::string, FrameParamConfig>&
{
    return mConfig;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
