/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowBlackScreenViaSurfaceflinger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowBlackScreenViaSurfaceflinger::ShowBlackScreenViaSurfaceflinger(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IDispStatusSender& dispStatusSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mDispStatusSender{dispStatusSender}
{
}

void ShowBlackScreenViaSurfaceflinger::onEnter()
{
    mEarlyHmiNotificationSender.showBlackScreenViaSurfaceflinger();

    mDispStatusSender.sendDisplayOff();

    if (mStateMachine.context().isVpsReady()) {
        vpsReady();
    }
}

void ShowBlackScreenViaSurfaceflinger::vpsReady()
{
    mStateMachine.setState(BootdStateId::FinishEarlyHmi);
}

void ShowBlackScreenViaSurfaceflinger::userStatusChanged()
{
    if (mStateMachine.context().isUserOn()) {
        mStateMachine.context().setBlackScreenOrShutdownAnim(true);
        mStateMachine.setState(BootdStateId::SystemStateDetectionOnBlackScreen);
    }
}

void ShowBlackScreenViaSurfaceflinger::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenAfterBlackScreen);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
