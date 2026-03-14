/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrAbstractState.h"
#include "IFdrStateMachine.h"

#include "FdrStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

FdrAbstractState::FdrAbstractState(IFdrStateMachine& stateMachine)
    : mStateMachine{stateMachine}
{
}

void FdrAbstractState::onEnter() {}
void FdrAbstractState::onExit() {}
void FdrAbstractState::onOpen(const std::string&, EFileOperationStatus, uint16_t) {}
void FdrAbstractState::onClose(uint16_t, EFileOperationStatus) {}
void FdrAbstractState::onRead(uint16_t, EFileOperationStatus, const std::vector<uint8_t>&) {}
void FdrAbstractState::onWrite(uint16_t, EFileOperationStatus) {}
void FdrAbstractState::onErase(uint16_t, EFileOperationStatus) {}
void FdrAbstractState::onVerify(uint16_t, EFileOperationStatus, const file_signature&) {}
void FdrAbstractState::onSign(uint16_t, EFileOperationStatus) {}
void FdrAbstractState::onTimeout(uint16_t) {}
void FdrAbstractState::onOpenTimeout(const std::string&) {}
void FdrAbstractState::readData(const std::string&, uint32_t) {}
void FdrAbstractState::stopReading() {}
void FdrAbstractState::transitionTo(FdrStateId id) { mStateMachine.transitionTo(id); }
IFdrFsmContext& FdrAbstractState::context() { return mStateMachine.getContext(); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
