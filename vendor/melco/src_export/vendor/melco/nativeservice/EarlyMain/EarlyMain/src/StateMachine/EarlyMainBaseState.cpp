/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainBaseState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMainBaseState::EarlyMainBaseState(IEarlyMainStateMachine& stateMachine)
    : mStateMachine{stateMachine}
{
}

void EarlyMainBaseState::onEnter() {}

void EarlyMainBaseState::onExit() {}

void EarlyMainBaseState::bootDaemonSubscribed() {}

void EarlyMainBaseState::bootDaemonReady() {}

void EarlyMainBaseState::terminationRequest()
{
    mStateMachine.setState(EarlyMainStateId::TerminationRequest);
}

void EarlyMainBaseState::earlyCameraSubscribed() {}

void EarlyMainBaseState::earlyCameraReady() {}

void EarlyMainBaseState::earlyCameraFinished() {}

void EarlyMainBaseState::userStatusChanged() {}

void EarlyMainBaseState::reverseGearChanged() {}

void EarlyMainBaseState::splashTimeout() {}

void EarlyMainBaseState::startupAnimationDisplayed() {}

void EarlyMainBaseState::timeout() {}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
