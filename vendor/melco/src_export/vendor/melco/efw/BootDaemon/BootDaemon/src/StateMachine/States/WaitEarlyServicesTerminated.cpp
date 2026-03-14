/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyServicesTerminated.h"

#include <IAnimationController.h>
#include <ICameraDaemonNotificationSender.h>
#include <IEarlyServicesNotificationSender.h>
#include <IEarlyStartCompleteSender.h>
#include <IHwComposerSwitcher.h>
#include <ITimer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitEarlyServicesTerminated::WaitEarlyServicesTerminated(
    IBootdStateMachine& sm,
    ICameraDaemonNotificationSender& cameraDaemonNotificationSender,
    IEarlyServicesNotificationSender& earlyServicesNotificationSender,
    IEarlyStartCompleteSender& earlyStartCompleteSender,
    ITimer& earlyMainWaitingTimer,
    IAnimationController& animationController,
    IHwComposerSwitcher& hwComposerSwitcher)
    : BootdBaseState{sm}
    , mCameraDaemonNotificationSender{cameraDaemonNotificationSender}
    , mEarlyServicesNotificationSender{earlyServicesNotificationSender}
    , mEarlyStartCompleteSender{earlyStartCompleteSender}
    , mEarlyMainWaitingTimer{earlyMainWaitingTimer}
    , mAnimationController{animationController}
    , mHwComposerSwitcher{hwComposerSwitcher}
{
}

void WaitEarlyServicesTerminated::onEnter()
{
    if (mStateMachine.context().isEarlyServicesFinished()) {
        earlyServicesFinished();
    }
    else {
        mEarlyServicesNotificationSender.bootDaemonReady();
        mEarlyMainWaitingTimer.start();
    }
}

void WaitEarlyServicesTerminated::earlyServicesFinished()
{
    onEarlyServicesTerminated();
    mStateMachine.setState(getNextState());
}

void WaitEarlyServicesTerminated::earlyCameraStatusChanged()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mEarlyMainWaitingTimer.stop();
        mStateMachine.setState(BootdStateId::WaitShiftPositionNormal);
    }
}

BootdStateId WaitEarlyServicesTerminated::getNextState()
{
    BootdStateId nextState = BootdStateId::ShowBlackScreenViaSurfaceflinger;

    if (mStateMachine.context().isUserOn()) {
        if (mStateMachine.context().isVpsReady() &&
            (!mStateMachine.context().isSwitchOnStatusTrue() ||
             mStateMachine.context().isEarlyMainWaitingTimeoutOccured())) {
            nextState = BootdStateId::FinishEarlyHmi;
        }
        else {
            nextState = mAnimationController.getNextDisplayState(mStateMachine.context());
        }
    }

    return nextState;
}

void WaitEarlyServicesTerminated::onEarlyServicesTerminated()
{
    mCameraDaemonNotificationSender.switchCameraRole();
    mEarlyStartCompleteSender.sendEarlyStartComplete();
}

void WaitEarlyServicesTerminated::onExit() { mHwComposerSwitcher.enableDisplaying(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
