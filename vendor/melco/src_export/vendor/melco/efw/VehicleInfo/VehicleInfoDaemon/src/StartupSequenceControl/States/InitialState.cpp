/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialState.h"

#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InitialState::InitialState(IStartupStateMachine& stateMachine, const IStartupStatesFactory& factory)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
{
}

auto InitialState::onAppStartColdboot() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::SubscribingToCpuCom));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
