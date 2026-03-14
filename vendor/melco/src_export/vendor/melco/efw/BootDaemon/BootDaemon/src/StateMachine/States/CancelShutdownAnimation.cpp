/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CancelShutdownAnimation.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

CancelShutdownAnimation::CancelShutdownAnimation(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IShutdownAnimationStatusSender& shutdownAnimationStatusSender,
    IAnimationController& animationController)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mShutdownAnimationStatusSender{shutdownAnimationStatusSender}
    , mAnimationController{animationController}
{
}

void CancelShutdownAnimation::onEnter() { mEarlyHmiNotificationSender.cancelShutdownAnimation(); }

void CancelShutdownAnimation::shutdownScreenDisplayEnd()
{
    mStateMachine.setState(mAnimationController.getNextDisplayState(mStateMachine.context()));
}

void CancelShutdownAnimation::onExit()
{
    mShutdownAnimationStatusSender.sendShutdownAnimationHide();
    mStateMachine.context().setBlackScreenOrShutdownAnim(false);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
