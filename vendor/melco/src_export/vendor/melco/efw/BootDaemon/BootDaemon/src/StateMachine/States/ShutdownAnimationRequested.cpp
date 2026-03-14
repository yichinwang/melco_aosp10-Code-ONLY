/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownAnimationRequested.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShutdownAnimationRequested::ShutdownAnimationRequested(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IShutdownAnimationStatusSender& shutdownAnimationStatusSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mShutdownAnimationStatusSender{shutdownAnimationStatusSender}
{
}

void ShutdownAnimationRequested::onEnter()
{
    mEarlyHmiNotificationSender.showShutdownAnimationViaSurfaceflinger();
    mShutdownAnimationStatusSender.sendShutdownAnimationShow();
}

void ShutdownAnimationRequested::shutdownScreenDisplayEnd()
{
    mShutdownAnimationStatusSender.sendShutdownAnimationHide();
    mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
}

void ShutdownAnimationRequested::shutdownAnimationRequestCancel()
{
    mStateMachine.context().setBlackScreenOrShutdownAnim(true);
    mStateMachine.setState(BootdStateId::CancelShutdownAnimation);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
