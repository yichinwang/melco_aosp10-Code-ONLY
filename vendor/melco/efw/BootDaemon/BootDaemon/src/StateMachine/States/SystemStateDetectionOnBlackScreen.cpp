/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStateDetectionOnBlackScreen.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SystemStateDetectionOnBlackScreen::SystemStateDetectionOnBlackScreen(
    IBootdStateMachine& sm,
    ISwitchOnStatusRequestSender& switchOnStatusRequestSender,
    IAnimationController& animationController)
    : BootdBaseState{sm}
    , mSwitchOnStatusRequestSender{switchOnStatusRequestSender}
    , mAnimationController{animationController}
{
}

void SystemStateDetectionOnBlackScreen::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        toNextState();
    }
    else {
        mSwitchOnStatusRequestSender.sendSwitchOnStatusRequest();
    }
}

void SystemStateDetectionOnBlackScreen::switchOnStatusChanged() { toNextState(); }

void SystemStateDetectionOnBlackScreen::vpsReady() { toNextState(); }

void SystemStateDetectionOnBlackScreen::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

void SystemStateDetectionOnBlackScreen::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenOnSystemStateDetectionBs);
}

void SystemStateDetectionOnBlackScreen::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void SystemStateDetectionOnBlackScreen::toNextState()
{
    const auto nextState = mAnimationController.getNextDisplayState(mStateMachine.context());
    mStateMachine.context().setBlackScreenOrShutdownAnim(false);
    mStateMachine.setState(nextState);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
