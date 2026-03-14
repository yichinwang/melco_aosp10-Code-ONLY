/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LdtConfigProvider.h"

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LdtConfigProvider::LdtConfigProvider(ICyclicConfigProvider& cyclicConfigProvider)
    : mCyclicConfigProvider{cyclicConfigProvider}
    , mCyclicDataSize{}
    , mCyclicPeriod{}

{
}

bool LdtConfigProvider::load()
{
    auto cyclicConfig = mCyclicConfigProvider.getCyclicConfig();

    mCyclicDataSize = cyclicConfig.mCyclicDataSize;
    mCyclicPeriod = cyclicConfig.mCyclicPeriod;

    MLOGI(LogFuncId::VID, LogId::LdtConfigProvider_LdtConfigProvider_configs, mCyclicDataSize,
          mCyclicPeriod);

    return true;
}

int LdtConfigProvider::getCyclicDataSize() const { return mCyclicDataSize; }

int LdtConfigProvider::getCyclicPeriod() const { return mCyclicPeriod; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
