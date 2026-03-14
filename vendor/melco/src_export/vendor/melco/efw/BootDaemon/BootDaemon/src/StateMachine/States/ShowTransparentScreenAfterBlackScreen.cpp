/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenAfterBlackScreen.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowTransparentScreenAfterBlackScreen::ShowTransparentScreenAfterBlackScreen(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& sender)
    : BootdBaseState{sm}
    , mEarlyHmiSender{sender}
{
}

void ShowTransparentScreenAfterBlackScreen::onEnter()
{
    mEarlyHmiSender.displayTouchViaSurfaceflinger();
}

void ShowTransparentScreenAfterBlackScreen::rvcCancelation()
{
    mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
