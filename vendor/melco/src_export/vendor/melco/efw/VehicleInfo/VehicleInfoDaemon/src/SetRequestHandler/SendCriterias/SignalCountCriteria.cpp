/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalCountCriteria.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SignalCountCriteria::SignalCountCriteria(uint8_t maxSignalCount)
    : mMaxSignalCount{maxSignalCount}
    , mSignalCount{0}
{
}

auto SignalCountCriteria::updateState(const ChangeRequestData&) -> void { mSignalCount++; }

auto SignalCountCriteria::isSendingEligible() -> bool { return mSignalCount > mMaxSignalCount; }

auto SignalCountCriteria::clearState() -> void { mSignalCount = 0; }

auto SignalCountCriteria::resetState(const ChangeRequestData&) -> void { mSignalCount = 1; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
