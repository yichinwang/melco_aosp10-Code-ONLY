/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FinishEarlyHmi.h"

#include <ICameraDaemonNotificationSender.h>
#include <IEarlyHmiNotificationSender.h>
#include <IEarlyServicesController.h>
#include <IHwComposerSwitcher.h>
#include <IVpdNotificationSenderWrapper.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

FinishEarlyHmi::FinishEarlyHmi(IBootdStateMachine& sm,
                               IEarlyHmiNotificationSender& earlyHmiNotificationSender,
                               ICameraDaemonNotificationSender& cameraDaemonNotificationSender,
                               IVpdNotificationSenderWrapper& vpdNotificationSenderWrapper,
                               IEarlyServicesController& earlyServicesController,
                               IHwComposerSwitcher& hwComposerSwitcher)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mCameraDaemonNotificationSender{cameraDaemonNotificationSender}
    , mVpdNotificationSender{vpdNotificationSenderWrapper}
    , mEarlyServicesController{earlyServicesController}
    , mHwComposerSwitcher{hwComposerSwitcher}
{
}

void FinishEarlyHmi::onEnter()
{
    mHwComposerSwitcher.enableDisplaying();

    mEarlyHmiNotificationSender.finishRole();
    mCameraDaemonNotificationSender.switchRoleOfTouchControl();

    mVpdNotificationSender.sendHandOffResponsibility(mStateMachine.context());
    mStateMachine.context().setHandOffResponsibilitySent();

    mEarlyServicesController.stopObservingUserStatus();

    if (mStateMachine.context().isEarlyHmiEndRequested() ||
        mStateMachine.context().isForcedCompletionRequested()) {
        endEarlyHmi();
    }
}

void FinishEarlyHmi::endEarlyHmi() { mStateMachine.setState(BootdStateId::RequestEndScreen); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
