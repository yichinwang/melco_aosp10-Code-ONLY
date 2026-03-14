/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseTimeoutProcessor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SetResponseTimeoutProcessor::SetResponseTimeoutProcessor(
    const std::map<TimerId, std::function<void()>>& timerFunctions)
    : mTimerFunctions{timerFunctions}
{
}

auto SetResponseTimeoutProcessor::onTimeout(const TimerId timerId) -> void
{
    const auto timeoutHandler = mTimerFunctions.find(timerId);
    if (timeoutHandler != mTimerFunctions.end()) {
        timeoutHandler->second();
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
