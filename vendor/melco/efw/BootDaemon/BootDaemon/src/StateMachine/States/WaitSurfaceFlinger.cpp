/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSurfaceFlinger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitSurfaceFlinger::WaitSurfaceFlinger(IBootdStateMachine& sm,
                                       ISurfaceflingerDetector& surfaceflingerDetector,
                                       ICpuComClient& cpuComClient)
    : BootdBaseState{sm}
    , mSurfaceflingerDetector{surfaceflingerDetector}
    , mCpuComClient{cpuComClient}
{
}

void WaitSurfaceFlinger::onEnter() { mSurfaceflingerDetector.start(); }

void WaitSurfaceFlinger::surfaceflingerAvailable()
{
    if (mStateMachine.context().isEarlyCameraOn()) {
        mStateMachine.setState(BootdStateId::WaitEarlyShiftPositionNormal);
    }
    else {
        mStateMachine.setState(BootdStateId::WaitCameraReady);
    }
}

void WaitSurfaceFlinger::onExit() { mCpuComClient.connect(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
