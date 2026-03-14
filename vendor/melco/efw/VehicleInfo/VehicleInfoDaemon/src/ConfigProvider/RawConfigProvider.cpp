/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawConfigProvider.h"

#include "CyclicConfigDefaults.h"
#include <VehicleInfoDaemonLog.h>

#include <algorithm>
#include <fstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

static const std::string kRawCyclicConfig = R"(
{
        "CyclicDataSize" : 8,
            "frames" : [
                {
                    "frame_size": 1,
                    "signals" : [
                        {
                           "size": 1
                        }
                    ]
                }
            ]
})";

static const std::string kRawCanSignalConfig = R"(
{
    "frames" : [
        {
            "frame_id" : 2,
            "signals" : [
                {
                }
            ]
        }
    ]
})";

RawConfigProvider::RawConfigProvider(IFileLoader& fileLoader)
    : mFileLoader{fileLoader}
{
}

auto RawConfigProvider::setConfigPathProvider(
    std::unique_ptr<IConfigPathProvider> configPathProvider) -> void
{
    mConfigPathProvider = std::move(configPathProvider);
}

auto RawConfigProvider::load() -> bool
{
    auto rawCyclicConfig{mFileLoader.getContent(getCyclicFilePath())};
    auto rawCanSignalConfig{mFileLoader.getContent(getCanSignalFilePath())};

    const bool configsLoaded{!rawCyclicConfig.empty() && !rawCanSignalConfig.empty()};

    if (configsLoaded) {
        mCyclicDataConfig = std::move(rawCyclicConfig);
        mCanSignalConfig = std::move(rawCanSignalConfig);
        MLOGI(LogFuncId::VID, LogId::RawConfigProvider_load_LoadedConfigsFromInternalStorage);
    }

    return configsLoaded;
}

auto RawConfigProvider::loadDummy() -> void
{
    mCyclicDataConfig = kRawCyclicConfig;
    mCanSignalConfig = kRawCanSignalConfig;
    MLOGI(LogFuncId::VID, LogId::RawConfigProvider_load_LoadedDefaultConfigs);
}

auto RawConfigProvider::getRawCyclicConfig() -> const std::string& { return mCyclicDataConfig; }

auto RawConfigProvider::getRawCanSignalConfig() -> const std::string& { return mCanSignalConfig; }

auto RawConfigProvider::getCyclicFilePath() const -> std::string
{
    std::string path;
    if (mConfigPathProvider != nullptr) {
        path = mConfigPathProvider->getRxConfigPath();
    }
    return path;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto RawConfigProvider::getCanSignalFilePath() const -> std::string
{
    std::string path;
    if (mConfigPathProvider != nullptr) {
        path = mConfigPathProvider->getTxConfigPath();
    }
    return path;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
