/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitStartupAnimationComplete.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitStartupAnimationComplete::WaitStartupAnimationComplete(IBootdStateMachine& sm)
    : BootdBaseState{sm}
{
}

void WaitStartupAnimationComplete::onEnter()
{
    if (mStateMachine.context().isStartupAnimationDisplayed()) {
        if (mStateMachine.context().isSwitchOnStatusTrue()) {
            mStateMachine.setState(BootdStateId::ShowDiViaSurfaceflinger);
        }
        else {
            mStateMachine.setState(BootdStateId::WaitVpsReadyOnIdle);
        }
    }
}

void WaitStartupAnimationComplete::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenOnStart);
}

void WaitStartupAnimationComplete::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void WaitStartupAnimationComplete::splashscreenDisplayEnd()
{
    if (mStateMachine.context().isSwitchOnStatusTrue()) {
        mStateMachine.setState(BootdStateId::ShowDiViaSurfaceflinger);
    }
    else {
        mStateMachine.setState(BootdStateId::WaitVpsReadyOnIdle);
    }
}

void WaitStartupAnimationComplete::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
