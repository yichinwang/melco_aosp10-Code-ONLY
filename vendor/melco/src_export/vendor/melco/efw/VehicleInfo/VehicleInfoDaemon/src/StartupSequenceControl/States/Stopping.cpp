/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Stopping.h"

#include "ILdtControl.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

Stopping::Stopping(IStartupStateMachine& stateMachine,
                   const IStartupStatesFactory& factory,
                   ILdtControl& ldtControl)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mLdtControl{ldtControl}
{
}

auto Stopping::enter() -> void { mLdtControl.cyclicDataReceiveStopNotify(); }

auto Stopping::onCancelEvent() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopped));
}

// LDT sends "Failed" status in case data is not valid, even after Stop Notify was sent.
auto Stopping::onFailEvent() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopped));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
