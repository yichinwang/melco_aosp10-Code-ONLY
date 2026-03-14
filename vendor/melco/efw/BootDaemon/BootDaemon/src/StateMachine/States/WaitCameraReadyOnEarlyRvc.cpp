/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitCameraReadyOnEarlyRvc.h"

#include <IEarlyServicesNotificationSender.h>
#include <ITimer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitCameraReadyOnEarlyRvc::WaitCameraReadyOnEarlyRvc(
    IBootdStateMachine& sm,
    IEarlyServicesNotificationSender& earlyServicesNotificationSender,
    ITimer& earlyMainWaitingTimer)
    : BootdBaseState{sm}
    , mEarlyServicesNotificationSender{earlyServicesNotificationSender}
    , mEarlyMainWaitingTimer{earlyMainWaitingTimer}
{
}

void WaitCameraReadyOnEarlyRvc::onEnter()
{
    if (mStateMachine.context().isCameraReady()) {
        cameraReady();
    }
}

void WaitCameraReadyOnEarlyRvc::cameraReady()
{
    mEarlyServicesNotificationSender.bootDaemonReady();
    mEarlyMainWaitingTimer.start();
    mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminationOnEarlyRvc);
}

void WaitCameraReadyOnEarlyRvc::earlyCameraStatusChanged()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mEarlyMainWaitingTimer.stop();
        mStateMachine.setState(BootdStateId::WaitEarlyShiftPositionNormal);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
