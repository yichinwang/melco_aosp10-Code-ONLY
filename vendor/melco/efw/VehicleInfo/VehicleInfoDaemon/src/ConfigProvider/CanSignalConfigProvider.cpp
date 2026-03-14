/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalConfigProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <SignalNameConverter.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CanSignalConfigProvider::CanSignalConfigProvider(IRawConfigProvider& rawConfigProvider,
                                                 ICanSignalConfigParser& configParser,
                                                 IConfigValiditySetter& configValiditySetter)
    : mRawConfigProvider(rawConfigProvider)
    , mConfigParser(configParser)
    , mConfigValiditySetter(configValiditySetter)
{
}

auto CanSignalConfigProvider::load() -> bool
{
    bool result{false};
    auto canSignals{mConfigParser.parseCanSignalConfig(mRawConfigProvider.getRawCanSignalConfig())};

    if (!canSignals.empty()) {
        mConfig.clear();

        for (auto& signal : canSignals) {
            auto signalName{common::SignalNameConverter::assembleFullName(
                signal.mChannelName, signal.mFrameName, signal.mSignalName)};
            mConfig.emplace(signalName, signal);
        }

        result = true;
    }
    else {
        mConfigValiditySetter.markInvalid();
        MLOGE(LogFuncId::VID_ERROR, CanSignalConfigProvider_ctor_Signals_not_configured);
        MLOGE(LogFuncId::VID, CanSignalConfigProvider_ctor_Signals_not_configured);
    }

    return result;
}

auto CanSignalConfigProvider::getCanSignalConfig()
    -> const std::unordered_map<std::string, CanSignalConfig>&
{
    return mConfig;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
