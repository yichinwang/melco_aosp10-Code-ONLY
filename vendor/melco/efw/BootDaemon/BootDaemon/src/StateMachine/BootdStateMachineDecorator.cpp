/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateMachineDecorator.h"
#include "IBootdFsmContext.h"
#include <ICameraDaemonNotificationSender.h>
#include <IEarlyCameraNotificationSender.h>
#include <IEarlyServicesNotificationSender.h>
#include <ITimer.h>
#include <IVpdNotificationSender.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

BootdStateMachineDecorator::BootdStateMachineDecorator(
    IBootdEventListener& eventListener,
    ICameraDaemonNotificationSender& cameraDaemonNotificationSender,
    IEarlyServicesNotificationSender& earlyServicesNotificationSender,
    IEarlyCameraNotificationSender& earlyCameraNotificationSender,
    IVpdNotificationSender& vpdNotificationSender,
    ITimer& earlyMainWaitingTimer,
    IBootdFsmContext& context)
    : mBootdEventListener{eventListener}
    , mCameraDaemonNotificationSender{cameraDaemonNotificationSender}
    , mEarlyServicesNotificationSender{earlyServicesNotificationSender}
    , mEarlyCameraNotificationSender{earlyCameraNotificationSender}
    , mVpdNotificationSender{vpdNotificationSender}
    , mEarlyMainWaitingTimer{earlyMainWaitingTimer}
    , mContext{context}
{
}

void BootdStateMachineDecorator::earlyHmiReady() { mBootdEventListener.earlyHmiReady(); }

void BootdStateMachineDecorator::disclaimerIsReadyToEnd()
{
    mBootdEventListener.disclaimerIsReadyToEnd();
}
void BootdStateMachineDecorator::splashscreenDisplayEnd()
{
    mBootdEventListener.splashscreenDisplayEnd();
}
void BootdStateMachineDecorator::shutdownScreenDisplayEnd()
{
    mBootdEventListener.shutdownScreenDisplayEnd();
}

void BootdStateMachineDecorator::vpsReady()
{
    if (mContext.isEarlyHmiEndRequested()) {
        mVpdNotificationSender.handOffResponsibilityStartupAnimationAndDiDisplayed();
    }

    mBootdEventListener.vpsReady();
}

void BootdStateMachineDecorator::endEarlyHmi() { mBootdEventListener.endEarlyHmi(); }

void BootdStateMachineDecorator::forcedCompletionEarlyServices()
{
    mBootdEventListener.forcedCompletionEarlyServices();
}

void BootdStateMachineDecorator::cameraDaemonSubscribed()
{
    if (mContext.isEarlyServicesFinished()) {
        mCameraDaemonNotificationSender.switchCameraRole();
    }
}

void BootdStateMachineDecorator::cameraReady() { mBootdEventListener.cameraReady(); }

void BootdStateMachineDecorator::rvcDisplayCompleted()
{
    mBootdEventListener.rvcDisplayCompleted();
}

void BootdStateMachineDecorator::rvcCancelation() { mBootdEventListener.rvcCancelation(); }

void BootdStateMachineDecorator::shutdownAnimationRequest()
{
    mBootdEventListener.shutdownAnimationRequest();
}
void BootdStateMachineDecorator::shutdownAnimationRequestCancel()
{
    mBootdEventListener.shutdownAnimationRequestCancel();
}

void BootdStateMachineDecorator::switchOnStatusTrue() { mBootdEventListener.switchOnStatusTrue(); }

void BootdStateMachineDecorator::switchOnStatusFalse()
{
    mBootdEventListener.switchOnStatusFalse();
}

void BootdStateMachineDecorator::userStatusOn() { mBootdEventListener.userStatusOn(); }
void BootdStateMachineDecorator::userStatusOff() { mBootdEventListener.userStatusOff(); }

void BootdStateMachineDecorator::earlyServicesFinished()
{
    mEarlyMainWaitingTimer.stop();
    mEarlyCameraNotificationSender.disconnect();
    mEarlyServicesNotificationSender.disconnect();
    mBootdEventListener.earlyServicesFinished();
}

void BootdStateMachineDecorator::earlyServicesFinishedStartupAndSplash()
{
    mEarlyMainWaitingTimer.stop();
    mEarlyCameraNotificationSender.disconnect();
    mEarlyServicesNotificationSender.disconnect();
    mBootdEventListener.earlyServicesFinishedStartupAndSplash();
}

void BootdStateMachineDecorator::earlyServicesFinishedStartupAnimDisplayed()
{
    mEarlyMainWaitingTimer.stop();
    mEarlyCameraNotificationSender.disconnect();
    mEarlyServicesNotificationSender.disconnect();
    mBootdEventListener.earlyServicesFinishedStartupAnimDisplayed();
}

void BootdStateMachineDecorator::earlyCameraOn() { mBootdEventListener.earlyCameraOn(); }

void BootdStateMachineDecorator::earlyCameraOff() { mBootdEventListener.earlyCameraOff(); }

void BootdStateMachineDecorator::surfaceflingerAvailable()
{
    mBootdEventListener.surfaceflingerAvailable();
}

void BootdStateMachineDecorator::earlyMainWaitingTimeout()
{
    mEarlyCameraNotificationSender.disconnect();
    mEarlyServicesNotificationSender.disconnect();
    mBootdEventListener.earlyMainWaitingTimeout();
}

void BootdStateMachineDecorator::commonTermination() { mBootdEventListener.commonTermination(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
