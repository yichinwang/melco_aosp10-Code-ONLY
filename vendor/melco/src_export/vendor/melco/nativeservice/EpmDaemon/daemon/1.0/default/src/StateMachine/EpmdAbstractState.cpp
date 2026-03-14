/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdAbstractState.h"

#include "IEpmdFsmContext.h"
#include "IEpmdStateMachine.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EpmdAbstractState::EpmdAbstractState(IEpmdStateMachine& stateMachine)
    : mStateMachine{stateMachine}
{
}

void EpmdAbstractState::onEnter() {}
void EpmdAbstractState::onExit() {}
void EpmdAbstractState::onStopDiagReadTimeout() {}

void EpmdAbstractState::onDisconnect() {}
void EpmdAbstractState::onStartUpdate(const std::string&) {}
void EpmdAbstractState::onContinueUpdate() {}
void EpmdAbstractState::onStopUpdate() { transitionTo(EpmdStateId::NormalOperation); }
void EpmdAbstractState::onStartupResult(ECheckStartupResult) {}
void EpmdAbstractState::onUsbConnectionTimeout() {}

void EpmdAbstractState::onOpen(const std::string&, EFileOperationStatus, uint16_t) {}
void EpmdAbstractState::onClose(uint16_t, EFileOperationStatus) {}
void EpmdAbstractState::onWrite(uint16_t, EFileOperationStatus) {}
void EpmdAbstractState::onErase(uint16_t, EFileOperationStatus) {}
void EpmdAbstractState::onVerify(uint16_t, EFileOperationStatus, const file_signature&) {}
void EpmdAbstractState::onSign(uint16_t, EFileOperationStatus) {}
void EpmdAbstractState::onTimeout(uint16_t) {}
void EpmdAbstractState::onOpenTimeout(const std::string&) {}

void EpmdAbstractState::onRebootError(ERebootError) {}

void EpmdAbstractState::onFileClosed() {}

void EpmdAbstractState::transitionTo(EpmdStateId stateId) { mStateMachine.transitionTo(stateId); }

IEpmdFsmContext& EpmdAbstractState::context() { return mStateMachine.context(); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
