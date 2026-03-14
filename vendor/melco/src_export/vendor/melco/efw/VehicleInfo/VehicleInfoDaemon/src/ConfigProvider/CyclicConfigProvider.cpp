/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicConfigProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CyclicConfigProvider::CyclicConfigProvider(IRawConfigProvider& configProvider,
                                           ICyclicConfigParser& cyclicConfigParser,
                                           IConfigValiditySetter& configValiditySetter)
    : mConfigProvider{configProvider}
    , mCyclicConfigParser{cyclicConfigParser}
    , mConfigValiditySetter{configValiditySetter}
    , mConfig{std::make_shared<CyclicDataConfig>()}
{
}

bool CyclicConfigProvider::load()
{
    bool result{true};
    auto config = mCyclicConfigParser.parse(mConfigProvider.getRawCyclicConfig());

    const std::lock_guard<std::mutex> lock(mConfigMutex);
    if (config == nullptr) {
        result = false;
        mConfig = std::make_shared<CyclicDataConfig>();
        mConfigValiditySetter.markInvalid();

        MLOGE(LogFuncId::VID_ERROR, CyclicConfigProvider_ctor_Config_is_null);
        MLOGE(LogFuncId::VID, CyclicConfigProvider_ctor_Config_is_null);
    } else {
        mConfig = config;
    }

    return result;
}

CyclicDataConfig CyclicConfigProvider::getCyclicConfig() {
    const std::lock_guard<std::mutex> lock(mConfigMutex);
    return *mConfig;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
