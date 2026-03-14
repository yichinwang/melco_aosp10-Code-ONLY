/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrStateMachine.h"

#include "IFdrFsmContext.h"
#include "IFdrState.h"
#include "IFdrStateFactory.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

FdrStateMachine::FdrStateMachine(IFdrStateFactory& stateFactory)
    : mFdrStateFactory{stateFactory}
{
}

IFdrFsmContext& FdrStateMachine::getContext() { return mContext; }

void FdrStateMachine::transitionTo(FdrStateId id)
{
    std::string oldStateName = "null";

    if (mState) {
        oldStateName = mState->getName();
        mState->onExit();
    }

    mState = mFdrStateFactory.getState(id, *this);

    MLOGI(LogId::FdrStateMachine_transitionTo, (oldStateName + " to " + mState->getName()).c_str());

    mState->onEnter();
}

void FdrStateMachine::onOpen(const std::string& fileName,
                             EFileOperationStatus status,
                             uint16_t handle)
{
    if (fileName == getContext().getCurrentFileName()) {
        MLOGI(LogId::FdrStateMachine_Received_Event,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onOpen(fileName, status, handle);
    }
}

void FdrStateMachine::onClose(uint16_t handle, EFileOperationStatus status)
{
    if (handle == getContext().getCurrentHandle()) {
        MLOGI(LogId::FdrStateMachine_Received_Event,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onClose(handle, status);
    }
}

void FdrStateMachine::onRead(uint16_t handle,
                             EFileOperationStatus status,
                             const std::vector<uint8_t>& data)
{
    if (handle == getContext().getCurrentHandle()) {
        MLOGI(LogId::FdrStateMachine_Received_Event,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onRead(handle, status, data);
    }
}

void FdrStateMachine::onWrite(uint16_t handle, EFileOperationStatus status)
{
    if (handle == getContext().getCurrentHandle()) {
        MLOGI(LogId::FdrStateMachine_Received_Event,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onWrite(handle, status);
    }
}

void FdrStateMachine::onTimeout(uint16_t handle)
{
    if (handle == getContext().getCurrentHandle()) {
        MLOGI(LogId::FdrStateMachine_Received_Event,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onTimeout(handle);
    }
}

void FdrStateMachine::onOpenTimeout(const std::string& fileName)
{
    if (fileName == getContext().getCurrentFileName()) {
        MLOGI(LogId::FdrStateMachine_Received_Event,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onOpenTimeout(fileName);
    }
}

void FdrStateMachine::readData(const std::string& fileName, uint32_t expectedSystemLogSize)
{
    MLOGI(LogId::FdrStateMachine_Received_Event,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->readData(fileName, expectedSystemLogSize);
}

void FdrStateMachine::stopReading()
{
    MLOGI(LogId::FdrStateMachine_Received_Event,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->stopReading();
}

// Ignore theese methods as FileDataReader doesn't use them
void FdrStateMachine::onErase(uint16_t, EFileOperationStatus) {}
void FdrStateMachine::onVerify(uint16_t, EFileOperationStatus, const file_signature&) {}
void FdrStateMachine::onSign(uint16_t, EFileOperationStatus) {}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
