/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has no logic inside and is
// used as a holder for other objects.

#include "ConfigProvider.h"
#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigProvider::ConfigProvider(IFileLoader& fileLoader)
    : mRawConfigProvider{fileLoader}
    , mCyclicConfigProvider(mRawConfigProvider, mJsonCyclicConfigParser, mConfigValidityState)
    , mLdtConfigProvider{mCyclicConfigProvider}
    , mCanSignalConfigProvider{mRawConfigProvider, mCanFrameConfigParser, mConfigValidityState}
    , mCyclicSignalConfigProvider{mCyclicConfigProvider}
{
}

bool ConfigProvider::load()
{
    return mRawConfigProvider.load() && mCyclicConfigProvider.load() && mLdtConfigProvider.load() &&
           mCanSignalConfigProvider.load() && mCyclicSignalConfigProvider.load();
}

void ConfigProvider::loadDummy()
{
    mRawConfigProvider.loadDummy();

    const bool isLoaded = mCyclicConfigProvider.load() && mLdtConfigProvider.load() &&
                          mCanSignalConfigProvider.load() && mCyclicSignalConfigProvider.load();

    if (!isLoaded) {
        MLOGW(LogFuncId::VID, LogId::ConfigProvider_loadDummy_all_configs_fail);
    }
}

IRawConfigProvider& ConfigProvider::getRawConfigProvider() { return mRawConfigProvider; }

ICyclicConfigProvider& ConfigProvider::getCyclicConfigProvider() { return mCyclicConfigProvider; }

IChangeMessageConfigProvider& ConfigProvider::getChangeMessageConfigProvider()
{
    return mChangeMessageConfigProvider;
}

ILdtConfigProvider& ConfigProvider::getLdtConfigProvider() { return mLdtConfigProvider; }

ICanSignalConfigProvider& ConfigProvider::getCanSignalConfigProvider()
{
    return mCanSignalConfigProvider;
}

CyclicSignalConfigProvider& ConfigProvider::getCyclicSignalConfigProvider()
{
    return mCyclicSignalConfigProvider;
}

IConfigValidityChecker& ConfigProvider::getConfigValidityChecker() { return mConfigValidityState; }

IConfigValiditySetter& ConfigProvider::getConfigValiditySetter() { return mConfigValidityState; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
