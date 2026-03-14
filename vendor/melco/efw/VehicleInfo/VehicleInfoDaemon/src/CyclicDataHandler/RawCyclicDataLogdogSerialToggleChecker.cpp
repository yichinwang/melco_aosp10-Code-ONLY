/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawCyclicDataLogdogSerialToggleChecker.h"
#include "IAndroidPropertySystem.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RawCyclicDataLogdogSerialToggleChecker::RawCyclicDataLogdogSerialToggleChecker(
    ICyclicDataLogger& logger,
    IAndroidPropertySystem& androidPropertySystem)
    : mRawCyclicDataLoggerLogdogserial{logger}
    , mAndroidPropertySystem{androidPropertySystem}
{
}

void RawCyclicDataLogdogSerialToggleChecker::logData(const std::vector<uint8_t>& data)
{
    std::string logPropValue;
    int result = mAndroidPropertySystem.propertyGet(mLogPropName, logPropValue);
    if (result != 0 && logPropValue == mLogEnabled) {
        mRawCyclicDataLoggerLogdogserial.logData(data);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
