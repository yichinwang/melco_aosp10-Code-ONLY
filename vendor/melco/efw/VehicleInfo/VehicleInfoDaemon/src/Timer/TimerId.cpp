/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TimerId.h"

#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

static const std::map<TimerId, const char*> kTimerIdMap = {
    {TimerId::InvalidId, "InvalidId"},
    {TimerId::WaitBeforeRepeatInfoStateDataRequest, "WaitBeforeRepeatInfoStateDataRequest"},
    {TimerId::WaitForLdtRecovery, "WaitForLdtRecovery"},
    {TimerId::WaitBeforeRestoreLdtCommunication, "WaitBeforeRestoreLdtCommunication"},
    {TimerId::WaitForCyclicDataRecv, "WaitForCyclicDataRecv"},
    {TimerId::WaitForSetRequestResponse, "WaitForSetRequestResponse"},
    {TimerId::WaitBeforeRepeatSetRequest, "WaitBeforeRepeatSetRequest"},
    {TimerId::WaitBeforeResendReceiveStartRequest, "WaitBeforeResendReceiveStartRequest"},
    {TimerId::WaitForValidDataFromLdt, "WaitForValidDataFromLdt"},
};

auto timerIdToString(const TimerId timerId) -> const char*
{
    const auto it = kTimerIdMap.find(timerId);

    return it != kTimerIdMap.end() ? it->second : "UNKNOWN_TIMER_ID";
}

auto isValidTimerIdMap() -> bool
{
    const auto lastTimerId = TimerId::WaitForValidDataFromLdt;

    return static_cast<uint8_t>(lastTimerId) + 1 == kTimerIdMap.size();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com