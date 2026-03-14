/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnSystemStateDetectionBs.h"

#include "IEarlyHmiNotificationSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowTransparentScreenOnSystemStateDetectionBs::ShowTransparentScreenOnSystemStateDetectionBs(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void ShowTransparentScreenOnSystemStateDetectionBs::onEnter()
{
    mEarlyHmiNotificationSender.displayTouchViaSurfaceflinger();
}

void ShowTransparentScreenOnSystemStateDetectionBs::rvcCancelation()
{
    mStateMachine.setState(BootdStateId::SystemStateDetectionOnBlackScreen);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
