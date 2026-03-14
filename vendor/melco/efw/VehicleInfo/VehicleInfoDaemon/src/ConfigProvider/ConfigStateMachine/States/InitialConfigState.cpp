/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialConfigState.h"
#include "ConfigStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InitialConfigState::InitialConfigState(IConfigStateMachine& stateMachine)
    : ConfigStateBase{stateMachine}
{
}

auto InitialConfigState::enter() -> void { mStateMachine.setState(ConfigStateId::LoadingDummy); }

auto InitialConfigState::getName() const -> std::string { return "InitialConfigState"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
