/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateMachineDecorator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMainStateMachineDecorator::EarlyMainStateMachineDecorator(
    IEarlyMainEventListener& eventListener,
    IEarlyCameraNotificationSender& earlyCameraNotificationSender,
    IEarlyMainFsmContext& context)
    : mEarlyMainEventListener{eventListener}
    , mEarlyCameraNotificationSender{earlyCameraNotificationSender}
    , mContext{context}
{
}

void EarlyMainStateMachineDecorator::bootDaemonSubscribed()
{
    mEarlyMainEventListener.bootDaemonSubscribed();
}

void EarlyMainStateMachineDecorator::bootDaemonReady()
{
    mEarlyMainEventListener.bootDaemonReady();
}

void EarlyMainStateMachineDecorator::terminationRequest()
{
    mEarlyMainEventListener.terminationRequest();
}

void EarlyMainStateMachineDecorator::earlyCameraSubscribed()
{
    mEarlyMainEventListener.earlyCameraSubscribed();
}

void EarlyMainStateMachineDecorator::earlyCameraReady()
{
    if (mContext.isReverseGearOn()) {
        mEarlyCameraNotificationSender.rvcOn();
    }
    else {
        mEarlyCameraNotificationSender.rvcOff();
    }

    mEarlyMainEventListener.earlyCameraReady();
}

void EarlyMainStateMachineDecorator::earlyCameraFinished()
{
    mEarlyMainEventListener.earlyCameraFinished();
}

void EarlyMainStateMachineDecorator::userStatusOn() { mEarlyMainEventListener.userStatusOn(); }

void EarlyMainStateMachineDecorator::userStatusOff() { mEarlyMainEventListener.userStatusOff(); }

void EarlyMainStateMachineDecorator::reverseGearOn() { mEarlyMainEventListener.reverseGearOn(); }

void EarlyMainStateMachineDecorator::reverseGearOff() { mEarlyMainEventListener.reverseGearOff(); }

void EarlyMainStateMachineDecorator::blackScreenDisplayed()
{
    mEarlyMainEventListener.blackScreenDisplayed();
}

void EarlyMainStateMachineDecorator::splashTimeout() { mEarlyMainEventListener.splashTimeout(); }

void EarlyMainStateMachineDecorator::startupAnimationDisplayed()
{
    mEarlyMainEventListener.startupAnimationDisplayed();
}

void EarlyMainStateMachineDecorator::timeout() { mEarlyMainEventListener.timeout(); }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
