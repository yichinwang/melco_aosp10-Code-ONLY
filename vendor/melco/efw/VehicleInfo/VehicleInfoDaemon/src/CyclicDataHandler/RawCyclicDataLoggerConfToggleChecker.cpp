/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawCyclicDataLoggerConfToggleChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RawCyclicDataLoggerConfToggleChecker::RawCyclicDataLoggerConfToggleChecker(
    ICyclicDataLogger& rawCyclicDataLoggerLogdog,
    ICyclicConfigProvider& cyclicConfigProvider)
    : mRawCyclicDataLoggerLogdog{rawCyclicDataLoggerLogdog}
    , mCyclicConfigProvider{cyclicConfigProvider}
    , mLogEnabled{false}
{
}

void RawCyclicDataLoggerConfToggleChecker::logData(const std::vector<uint8_t>& data)
{
    if (mLogEnabled && data != mLastReceivedData) {
        mRawCyclicDataLoggerLogdog.logData(data);
        mLastReceivedData = data;
    }
}

void RawCyclicDataLoggerConfToggleChecker::onConfigUpdated()
{
    mLogEnabled = mCyclicConfigProvider.getCyclicConfig().mLogEnabled;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
