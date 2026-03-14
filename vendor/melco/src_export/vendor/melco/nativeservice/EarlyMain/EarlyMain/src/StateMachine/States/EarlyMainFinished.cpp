/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainFinished.h"
#include "IDisplayResourceReleaser.h"
#include <IBootDaemonNotificationSender.h>
#include <IVcpuInfoController.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMainFinished::EarlyMainFinished(IEarlyMainStateMachine& sm,
                                     IBootDaemonNotificationSender& bootDaemonNotificationSender,
                                     IVcpuInfoController& vcpuInfoController,
                                     IDisplayResourceReleaser& displayResourceReleaser)
    : EarlyMainBaseState(sm)
    , mBootDaemonNotificationSender(bootDaemonNotificationSender)
    , mVcpuInfoController(vcpuInfoController)
    , mDisplayResourceReleaser(displayResourceReleaser)
{
}

void EarlyMainFinished::onEnter()
{
    mDisplayResourceReleaser.freeDisplayResources();
    if (mStateMachine.context().isStartupAnimationDisplayed()) {
        if (mStateMachine.context().isSplashDisplayed()) {
            mBootDaemonNotificationSender.earlyServicesFinishedStartupAndSplash();
        }
        else {
            mBootDaemonNotificationSender.earlyServicesFinishedStartupAnimDisplayed();
        }
    }
    else {
        mBootDaemonNotificationSender.earlyServicesFinished();
    }
    mVcpuInfoController.stopPollingVcpuNodes();
    mStateMachine.setState(EarlyMainStateId::WaitSuspend);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
