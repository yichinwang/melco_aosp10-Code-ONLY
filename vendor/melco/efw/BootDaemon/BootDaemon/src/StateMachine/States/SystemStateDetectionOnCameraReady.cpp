/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemStateDetectionOnCameraReady.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SystemStateDetectionOnCameraReady::SystemStateDetectionOnCameraReady(
    IBootdStateMachine& sm,
    ISwitchOnStatusRequestSender& switchOnStatusRequestSender)
    : BootdBaseState{sm}
    , mSwitchOnStatusRequestSender{switchOnStatusRequestSender}
{
}

void SystemStateDetectionOnCameraReady::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        vpsReady();
    }
    else {
        mSwitchOnStatusRequestSender.sendSwitchOnStatusRequest();
    }
}

void SystemStateDetectionOnCameraReady::switchOnStatusChanged()
{
    if (mStateMachine.context().isSwitchOnStatusTrue()) {
        mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminated);
    }
    else {
        mStateMachine.setState(BootdStateId::WaitVpsReadyOnStart);
    }
}

void SystemStateDetectionOnCameraReady::vpsReady()
{
    mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminated);
}

void SystemStateDetectionOnCameraReady::earlyCameraStatusChanged()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(BootdStateId::WaitShiftPositionNormalOnCameraReady);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
