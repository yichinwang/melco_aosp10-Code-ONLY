/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ForcedCompletionEarlyServices.h"

#include "ICameraDaemonNotificationSender.h"
#include "IEarlyHmiNotificationSender.h"
#include "IEarlyServicesController.h"
#include "IEarlyServicesNotificationSender.h"
#include "IEarlyStartCompleteSender.h"
#include "IHwComposerSwitcher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ForcedCompletionEarlyServices::ForcedCompletionEarlyServices(
    IBootdStateMachine& sm,
    IEarlyServicesNotificationSender& earlyServicesNotificationSender,
    IEarlyServicesController& earlyServicesController,
    ICameraDaemonNotificationSender& cameraDaemonNotificationSender,
    IEarlyStartCompleteSender& earlyStartCompleteSender,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender,
    IHwComposerSwitcher& hwComposerSwitcher)
    : BootdBaseState{sm}
    , mEarlyServicesNotificationSender{earlyServicesNotificationSender}
    , mEarlyServicesController{earlyServicesController}
    , mCameraDaemonNotificationSender{cameraDaemonNotificationSender}
    , mEarlyStartCompleteSender{earlyStartCompleteSender}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
    , mHwComposerSwitcher{hwComposerSwitcher}
{
}

void ForcedCompletionEarlyServices::onEnter()
{
    if (mStateMachine.context().isEarlyServicesFinished()) {
        if (mStateMachine.context().isHandOffResponsibilitySent()) {
            mStateMachine.setState(BootdStateId::RequestEndScreen);
        }
        else {
            mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
        }
    }
    else {
        mEarlyServicesNotificationSender.terminationRequest();
    }
}

void ForcedCompletionEarlyServices::earlyServicesFinished()
{
    mCameraDaemonNotificationSender.switchCameraRole();
    mEarlyStartCompleteSender.sendEarlyStartComplete();
    mEarlyServicesController.stopObservingEarlyServicesStatuses();
    mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
}

void ForcedCompletionEarlyServices::earlyCameraStatusChanged()
{
    if (!mStateMachine.context().isEarlyCameraOn()) {
        mEarlyHmiNotificationSender.hideTouchScreen();
    }
}

void ForcedCompletionEarlyServices::onExit() { mHwComposerSwitcher.enableDisplaying(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
