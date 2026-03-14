/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitVpsReadyOnStart.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitVpsReadyOnStart::WaitVpsReadyOnStart(IBootdStateMachine& sm)
    : BootdBaseState{sm}
{
}

void WaitVpsReadyOnStart::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        vpsReady();
    }
}

void WaitVpsReadyOnStart::vpsReady()
{
    mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminated);
}

void WaitVpsReadyOnStart::switchOnStatusChanged()
{
    if (mStateMachine.context().isSwitchOnStatusTrue()) {
        mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminated);
    }
}

void WaitVpsReadyOnStart::earlyCameraStatusChanged()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(BootdStateId::WaitShiftPositionNormal);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
