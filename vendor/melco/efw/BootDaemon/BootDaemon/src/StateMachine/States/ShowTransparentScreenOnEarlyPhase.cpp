/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnEarlyPhase.h"

#include "IEarlyHmiNotificationSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

ShowTransparentScreenOnEarlyPhase::ShowTransparentScreenOnEarlyPhase(
    IBootdStateMachine& sm,
    IEarlyHmiNotificationSender& earlyHmiNotificationSender)
    : BootdBaseState{sm}
    , mEarlyHmiNotificationSender{earlyHmiNotificationSender}
{
}

void ShowTransparentScreenOnEarlyPhase::onEnter()
{
    mEarlyHmiNotificationSender.displayTouchViaSurfaceflinger();
}

void ShowTransparentScreenOnEarlyPhase::rvcCancelation()
{
    mStateMachine.setState(BootdStateId::SystemStateDetectionOnEarlyRvc);
}

void ShowTransparentScreenOnEarlyPhase::vpsReady()
{
    mStateMachine.context().setRvcOnAndroidPhaseDetected();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
