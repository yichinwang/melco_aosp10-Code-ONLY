/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStateDetectionOnEarlyRvc.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SystemStateDetectionOnEarlyRvc::SystemStateDetectionOnEarlyRvc(
    IBootdStateMachine& sm,
    ISwitchOnStatusRequestSender& switchOnStatusRequestSender,
    IAnimationController& animationController)
    : BootdBaseState{sm}
    , mSwitchOnStatusRequestSender{switchOnStatusRequestSender}
    , mAnimationController{animationController}
{
}

void SystemStateDetectionOnEarlyRvc::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        toNextState();
    }
    else {
        mSwitchOnStatusRequestSender.sendSwitchOnStatusRequest();
    }
}

void SystemStateDetectionOnEarlyRvc::vpsReady() { toNextState(); }

void SystemStateDetectionOnEarlyRvc::switchOnStatusChanged() { toNextState(); }

void SystemStateDetectionOnEarlyRvc::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

void SystemStateDetectionOnEarlyRvc::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenOnEarlyPhase);
}

void SystemStateDetectionOnEarlyRvc::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void SystemStateDetectionOnEarlyRvc::toNextState()
{
    if (mStateMachine.context().isSwitchOnStatusTrue()) {
        mStateMachine.setState(mAnimationController.getNextDisplayState(mStateMachine.context()));
    }
    else {
        if (mStateMachine.context().isEarlyMainWaitingTimeoutOccured() &&
            mStateMachine.context().isVpsReady()) {
            mStateMachine.setState(BootdStateId::FinishEarlyHmi);
        }
        else {
            mStateMachine.setState(BootdStateId::RequestSplashScreen);
        }
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
