/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSplashComplete.h"

#include <IEarlyCameraNotificationSender.h>
#include <ITimer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

WaitSplashComplete::WaitSplashComplete(
    IEarlyMainStateMachine& sm,
    IEarlyCameraNotificationSender& earlyCameraNotificationSender,
    ITimer& earlyCameraFinishedTimer)
    : EarlyMainBaseState(sm)
    , mEarlyCameraNotificationSender(earlyCameraNotificationSender)
    , mEarlyCameraFinisherTimer(earlyCameraFinishedTimer)
{
}

void WaitSplashComplete::onEnter()
{
    mEarlyCameraNotificationSender.terminateEarlyCamera();
    mEarlyCameraFinisherTimer.start();

    if (mStateMachine.context().isSplashDisplayed()) {
        splashTimeout();
    }
}

void WaitSplashComplete::splashTimeout()
{
    if (mStateMachine.context().isReverseGearOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowFinalBlackScreen);
    }
    else {
        mStateMachine.setState(EarlyMainStateId::WaitEarlyCameraFinished);
    }
}

void WaitSplashComplete::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowFinalBlackScreen);
    }
}

void WaitSplashComplete::reverseGearChanged()
{
    if (mStateMachine.context().isReverseGearOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowFinalBlackScreen);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
