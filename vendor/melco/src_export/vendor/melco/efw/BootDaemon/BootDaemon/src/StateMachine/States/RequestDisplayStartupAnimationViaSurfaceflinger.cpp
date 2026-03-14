/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestDisplayStartupAnimationViaSurfaceflinger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

RequestDisplayStartupAnimationViaSurfaceflinger::RequestDisplayStartupAnimationViaSurfaceflinger(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IDispStatusSender& dispStatusSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mDispStatusSender{dispStatusSender}
{
}

void RequestDisplayStartupAnimationViaSurfaceflinger::onEnter()
{
    mEarlyHmiNotificationSender.showStartupAnimationViaSurfaceflinger();
    mStateMachine.context().setStartupAnimationRequested(true);
    mDispStatusSender.sendSplashscreenDisplay();
    mStateMachine.setState(BootdStateId::WaitStartupAnimationComplete);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
