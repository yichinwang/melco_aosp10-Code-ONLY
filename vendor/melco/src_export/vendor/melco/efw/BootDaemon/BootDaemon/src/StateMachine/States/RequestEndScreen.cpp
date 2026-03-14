/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestEndScreen.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

RequestEndScreen::RequestEndScreen(IBootdStateMachine& sm,
                                   IEarlyHmiNotificationSender& ealryHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{ealryHmiNotificationSender}
{
}

void RequestEndScreen::onEnter()
{
    mEarlyHmiNotificationSender.endScreen();
    mStateMachine.setState(BootdStateId::WaitSuspend);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
