/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyShiftPositionNormal.h"

#include <IEarlyHmiNotificationSender.h>
#include <IEarlyServicesNotificationSender.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitEarlyShiftPositionNormal::WaitEarlyShiftPositionNormal(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IEarlyServicesNotificationSender& earlyServicesNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mEarlyServicesNotificationSender{earlyServicesNotificationSender}
{
}

void WaitEarlyShiftPositionNormal::onEnter()
{
    if (mStateMachine.context().isCameraReady()) {
        cameraReady();
    }
}

void WaitEarlyShiftPositionNormal::onExit() { mEarlyHmiNotificationSender.hideTouchScreen(); }

void WaitEarlyShiftPositionNormal::earlyCameraStatusChanged()
{
    if (!mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(BootdStateId::WaitCameraReadyOnEarlyRvc);
    }
}

void WaitEarlyShiftPositionNormal::earlyServicesFinished()
{
    mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc);
}

void WaitEarlyShiftPositionNormal::cameraReady()
{
    mEarlyServicesNotificationSender.bootDaemonReady();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
