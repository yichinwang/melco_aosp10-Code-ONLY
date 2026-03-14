/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupBaseState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

StartupBaseState::StartupBaseState(IStartupStateMachine& stateMachine)
    : mStateMachine{stateMachine}
{
}

auto StartupBaseState::enter() -> void {}

auto StartupBaseState::exit() -> void {}

auto StartupBaseState::onAppRestart() -> void {}

auto StartupBaseState::onAppResume() -> void {}

auto StartupBaseState::onAppStartColdboot() -> void {}

auto StartupBaseState::onAppStartNa() -> void {}

auto StartupBaseState::onAppStop() -> void {}

auto StartupBaseState::onCancelEvent() -> void {}

auto StartupBaseState::onCyclicDataReceive() -> void {}

auto StartupBaseState::onFailEvent() -> void {}

auto StartupBaseState::vehicleInfoStateDataResponse(const bool) -> void {}

auto StartupBaseState::onTimeout(const TimerId) -> void {}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
