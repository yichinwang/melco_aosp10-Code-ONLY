/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenViaSurfaceflinger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowTransparentScreenViaSurfaceflinger::ShowTransparentScreenViaSurfaceflinger(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void ShowTransparentScreenViaSurfaceflinger::onEnter()
{
    mEarlyHmiNotificationSender.displayTouchViaSurfaceflinger();
}

void ShowTransparentScreenViaSurfaceflinger::rvcCancelation()
{
    mStateMachine.setState(BootdStateId::ShowDiViaSurfaceflinger);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
