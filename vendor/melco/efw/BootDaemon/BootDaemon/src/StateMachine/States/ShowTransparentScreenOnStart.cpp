/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnStart.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowTransparentScreenOnStart::ShowTransparentScreenOnStart(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IAnimationController& animationController)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mAnimationController{animationController}
{
}

void ShowTransparentScreenOnStart::onEnter()
{
    mEarlyHmiNotificationSender.displayTouchViaSurfaceflinger();
}

void ShowTransparentScreenOnStart::vpsReady()
{
    mStateMachine.context().setRvcOnAndroidPhaseDetected();
}

void ShowTransparentScreenOnStart::rvcCancelation()
{
    mStateMachine.setState(mAnimationController.getNextDisplayState(mStateMachine.context()));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
