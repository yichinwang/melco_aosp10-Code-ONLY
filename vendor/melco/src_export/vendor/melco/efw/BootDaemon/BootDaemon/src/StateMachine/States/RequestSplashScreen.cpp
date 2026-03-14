/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestSplashScreen.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

RequestSplashScreen::RequestSplashScreen(IBootdStateMachine& sm,
                                         IEarlyHmiNotificationSender& earlyHmiNotificationSender,
                                         IDispStatusSender& dispStatusSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mDisplayStatusSender{dispStatusSender}
{
}

void RequestSplashScreen::onEnter()
{
    mEarlyHmiNotificationSender.displaySplashScreenViaSurfaceflinger();
    mDisplayStatusSender.sendSplashscreenDisplay();
}

void RequestSplashScreen::onExit() { mStateMachine.context().setStartupAnimationRequested(true); }

void RequestSplashScreen::splashscreenDisplayEnd()
{
    mStateMachine.setState(BootdStateId::WaitVpsReadyOnIdle);
}

void RequestSplashScreen::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenOnIdle);
}

void RequestSplashScreen::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void RequestSplashScreen::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
