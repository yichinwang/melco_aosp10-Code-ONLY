/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStateBase.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigStateBase::ConfigStateBase(IConfigStateMachine& stateMachine)
    : mStateMachine{stateMachine}
{
}

auto ConfigStateBase::enter() -> void {}

auto ConfigStateBase::exit() -> void {}

auto ConfigStateBase::getName() const -> std::string { return "ConfigStateBase"; }

auto ConfigStateBase::stateChangeNotification(const std::vector<uint8_t>&) -> void {}

auto ConfigStateBase::onTimeout(TimerId) -> void {}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
