/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitAcceptButton.h"

#include <LogKpi.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitAcceptButton::WaitAcceptButton(IBootdStateMachine& sm,
                                   IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void WaitAcceptButton::onEnter()
{
    common::printMarker("BootDaemon: show accept button");
    mEarlyHmiNotificationSender.showAcceptButton();
}

void WaitAcceptButton::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

void WaitAcceptButton::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenViaSurfaceflinger);
}

void WaitAcceptButton::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void WaitAcceptButton::disclaimerIsReadyToEnd()
{
    common::printMarker("BootDaemon: accept button pressed");
    mStateMachine.setState(BootdStateId::FinishEarlyHmi);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
