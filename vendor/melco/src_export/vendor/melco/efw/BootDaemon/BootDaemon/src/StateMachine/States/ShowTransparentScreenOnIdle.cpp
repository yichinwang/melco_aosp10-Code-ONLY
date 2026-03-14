/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnIdle.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowTransparentScreenOnIdle::ShowTransparentScreenOnIdle(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void ShowTransparentScreenOnIdle::onEnter()
{
    mEarlyHmiNotificationSender.displayTouchViaSurfaceflinger();
}

void ShowTransparentScreenOnIdle::vpsReady()
{
    mStateMachine.context().setRvcOnAndroidPhaseDetected();
}

void ShowTransparentScreenOnIdle::rvcCancelation()
{
    mStateMachine.setState(BootdStateId::RequestSplashScreen);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
