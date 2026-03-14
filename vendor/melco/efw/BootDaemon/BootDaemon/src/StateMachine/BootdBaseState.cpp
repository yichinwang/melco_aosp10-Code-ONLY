/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdBaseState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

BootdBaseState::BootdBaseState(IBootdStateMachine& stateMachine)
    : mStateMachine{stateMachine}
{
}

void BootdBaseState::onEnter() {}
void BootdBaseState::onExit() {}
void BootdBaseState::earlyHmiReady() {}
void BootdBaseState::disclaimerIsReadyToEnd() {}
void BootdBaseState::splashscreenDisplayEnd() {}
void BootdBaseState::shutdownScreenDisplayEnd() {}
void BootdBaseState::cameraReady() {}
void BootdBaseState::rvcDisplayCompleted() {}
void BootdBaseState::rvcCancelation() {}
void BootdBaseState::vpsReady() {}
void BootdBaseState::endEarlyHmi() {}
void BootdBaseState::forcedCompletionEarlyServices()
{
    mStateMachine.setState(BootdStateId::ForcedCompletionEarlyServices);
}
void BootdBaseState::shutdownAnimationRequest() {}
void BootdBaseState::shutdownAnimationRequestCancel() {}
void BootdBaseState::switchOnStatusChanged() {}
void BootdBaseState::userStatusChanged() {}
void BootdBaseState::earlyServicesFinished() {}
void BootdBaseState::startupAnimationDisplayStatusChanged() {}
void BootdBaseState::surfaceflingerAvailable() {}
void BootdBaseState::earlyCameraStatusChanged() {}

void BootdBaseState::commonTermination() { mStateMachine.setState(BootdStateId::WaitSuspend); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
