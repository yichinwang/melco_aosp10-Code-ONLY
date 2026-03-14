/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitCameraReady.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitCameraReady::WaitCameraReady(IBootdStateMachine& sm)
    : BootdBaseState{sm}
{
}

void WaitCameraReady::onEnter()
{
    if (mStateMachine.context().isCameraReady()) {
        cameraReady();
    }
}

void WaitCameraReady::cameraReady()
{
    if (mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::SystemStateDetectionOnCameraReady);
    }
    else {
        mStateMachine.setState(BootdStateId::WaitEarlyServicesTerminated);
    }
}

void WaitCameraReady::earlyCameraStatusChanged()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(BootdStateId::WaitShiftPositionNormal);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
