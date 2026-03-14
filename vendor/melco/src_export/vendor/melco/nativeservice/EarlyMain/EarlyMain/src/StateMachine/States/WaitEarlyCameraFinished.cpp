/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyCameraFinished.h"

#include "ITimer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

WaitEarlyCameraFinished::WaitEarlyCameraFinished(
    IEarlyMainStateMachine& sm,
    IEarlyCameraNotificationSender& earlyCameraNotificationSender,
    ITimer& earlyCameraFinishedTimer)
    : EarlyMainBaseState(sm)
    , mEarlyCameraNotificationSender(earlyCameraNotificationSender)
    , mEarlyCameraFinishedTimer(earlyCameraFinishedTimer)
{
}

void WaitEarlyCameraFinished::onEnter()
{
    if (mStateMachine.context().isEarlyCameraReady() &&
        !mStateMachine.context().isEarlyCameraFinished()) {
        mEarlyCameraNotificationSender.terminateEarlyCamera();
        mEarlyCameraFinishedTimer.start();
    }
    else {
        mStateMachine.setState(EarlyMainStateId::EarlyMainFinished);
    }
}

void WaitEarlyCameraFinished::earlyCameraFinished()
{
    mStateMachine.setState(EarlyMainStateId::EarlyMainFinished);
}

void WaitEarlyCameraFinished::reverseGearChanged()
{
    if (mStateMachine.context().isReverseGearOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowFinalBlackScreen);
    }
}

void WaitEarlyCameraFinished::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowFinalBlackScreen);
    }
}

void WaitEarlyCameraFinished::timeout()
{
    mStateMachine.setState(EarlyMainStateId::EarlyMainFinished);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
