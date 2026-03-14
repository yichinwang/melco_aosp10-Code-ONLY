/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyServicesTerminationOnEarlyRvc.h"

#include <ICameraDaemonNotificationSender.h>
#include <IEarlyStartCompleteSender.h>
#include <IHwComposerSwitcher.h>
#include <ITimer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitEarlyServicesTerminationOnEarlyRvc::WaitEarlyServicesTerminationOnEarlyRvc(
    IBootdStateMachine& sm,
    ICameraDaemonNotificationSender& cameraDaemonNotificationSender,
    IEarlyStartCompleteSender& earlyStartCompleteSender,
    ITimer& earlyMainWaitingTimer,
    IHwComposerSwitcher& hwComposerSwitcher)
    : BootdBaseState{sm}
    , mCameraDaemonNotificationSender{cameraDaemonNotificationSender}
    , mEarlyStartCompleteSender{earlyStartCompleteSender}
    , mEarlyMainWaitingTimer{earlyMainWaitingTimer}
    , mHwComposerSwitcher{hwComposerSwitcher}
{
}

void WaitEarlyServicesTerminationOnEarlyRvc::onEnter()
{
    if (mStateMachine.context().isEarlyServicesFinished()) {
        earlyServicesFinished();
    }
}

void WaitEarlyServicesTerminationOnEarlyRvc::earlyServicesFinished()
{
    onEarlyServicesTerminated();
    mStateMachine.setState(BootdStateId::SystemStateDetectionOnEarlyRvc);
}

void WaitEarlyServicesTerminationOnEarlyRvc::earlyCameraStatusChanged()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mEarlyMainWaitingTimer.stop();
        mStateMachine.setState(BootdStateId::WaitEarlyShiftPositionNormal);
    }
}

void WaitEarlyServicesTerminationOnEarlyRvc::onEarlyServicesTerminated()
{
    mCameraDaemonNotificationSender.switchCameraRole();
    mEarlyStartCompleteSender.sendEarlyStartComplete();
}

void WaitEarlyServicesTerminationOnEarlyRvc::onExit() { mHwComposerSwitcher.enableDisplaying(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
