/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitShiftPositionNormal.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitShiftPositionNormal::WaitShiftPositionNormal(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void WaitShiftPositionNormal::onExit() { mEarlyHmiNotificationSender.hideTouchScreen(); }

void WaitShiftPositionNormal::earlyCameraStatusChanged()
{
    if (!mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(getNextState());
    }
}

void WaitShiftPositionNormal::earlyServicesFinished() { mStateMachine.setState(getNextState()); }

BootdStateId WaitShiftPositionNormal::getNextState()
{
    BootdStateId nextState{BootdStateId::WaitEarlyServicesTerminated};
    if (!mStateMachine.context().isCameraReady()) {
        nextState = BootdStateId::WaitCameraReady;
    }
    else {
        if ((!mStateMachine.context().isSwitchOnStatusTrue()) &&
            (!mStateMachine.context().isVpsReady())) {
            nextState = BootdStateId::WaitVpsReadyOnStart;
        }
    }

    return nextState;
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
