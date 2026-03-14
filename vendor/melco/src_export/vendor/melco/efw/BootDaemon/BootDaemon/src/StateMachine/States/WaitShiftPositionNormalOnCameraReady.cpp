/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitShiftPositionNormalOnCameraReady.h"

#include "IEarlyHmiNotificationSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitShiftPositionNormalOnCameraReady::WaitShiftPositionNormalOnCameraReady(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void WaitShiftPositionNormalOnCameraReady::onExit()
{
    mEarlyHmiNotificationSender.hideTouchScreen();
}

void WaitShiftPositionNormalOnCameraReady::earlyCameraStatusChanged()
{
    if (!mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(BootdStateId::WaitCameraReady);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
