/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitVpsReadyOnIdle.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitVpsReadyOnIdle::WaitVpsReadyOnIdle(IBootdStateMachine& sm,
                                       ISwitchOnStatusRequestSender& switchOnStatusRequestSender)
    : BootdBaseState{sm}
    , mSwitchOnStatusRequestSender{switchOnStatusRequestSender}
{
}

void WaitVpsReadyOnIdle::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        vpsReady();
    }
    else {
        mSwitchOnStatusRequestSender.sendSwitchOnStatusRequest();
    }
}

void WaitVpsReadyOnIdle::vpsReady()
{
    if (mStateMachine.context().isSwitchOnStatusTrue()) {
        mStateMachine.setState(BootdStateId::ShowDiViaSurfaceflinger);
    }
    else {
        mStateMachine.setState(BootdStateId::FinishEarlyHmi);
    }
}

void WaitVpsReadyOnIdle::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

void WaitVpsReadyOnIdle::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenOnIdle);
}

void WaitVpsReadyOnIdle::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void WaitVpsReadyOnIdle::switchOnStatusChanged()
{
    if (mStateMachine.context().isSwitchOnStatusTrue()) {
        mStateMachine.setState(BootdStateId::ShowDiViaSurfaceflinger);
    }
    else {
        if (mStateMachine.context().isVpsReady()) {
            mStateMachine.setState(BootdStateId::FinishEarlyHmi);
        }
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
