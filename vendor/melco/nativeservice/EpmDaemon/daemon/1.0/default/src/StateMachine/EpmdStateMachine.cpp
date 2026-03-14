/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdStateMachine.h"

#include "Defs.h"
#include "IEpmdStateFactory.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EpmdStateMachine::EpmdStateMachine(IEpmdStateFactory& stateFactory)
    : mStateFactory{stateFactory}
{
}

IEpmdFsmContext& EpmdStateMachine::context() { return mContext; }

void EpmdStateMachine::transitionTo(EpmdStateId stateId)
{
    std::string oldStateName = "null";

    if (mState) {
        oldStateName = mState->getName();
        mState->onExit();
    }

    mState = mStateFactory.getState(stateId, *this);

    MLOGI(LogId::EpmdStateMachine_transitionTo,
          (oldStateName + " to " + mState->getName()).c_str());

    mState->onEnter();
}

void EpmdStateMachine::onDisconnect()
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onDisconnect();
}

void EpmdStateMachine::onStartUpdate(const std::string& path)
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onStartUpdate(path);
}

void EpmdStateMachine::onContinueUpdate()
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onContinueUpdate();
}

void EpmdStateMachine::onStopUpdate()
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onStopUpdate();
}

void EpmdStateMachine::onStartupResult(ECheckStartupResult result)
{
    MLOGI(
        LogId::EpmdStateMachine_eventReceived,
        (std::string{__func__} + " value: " + toString(result) + ", in state " + mState->getName())
            .c_str());
    context().setStartupResult(result);
    mState->onStartupResult(result);
}

void EpmdStateMachine::onStopDiagReadTimeout()
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onStopDiagReadTimeout();
}

void EpmdStateMachine::onUsbConnectionTimeout()
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onUsbConnectionTimeout();
}

void EpmdStateMachine::onOpen(const std::string& path, EFileOperationStatus status, uint16_t handle)
{
    if (path == FW_FILE_PATH || path == CFG_FILE_PATH) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onOpen(path, status, handle);
    }
}

void EpmdStateMachine::onClose(uint16_t handle, EFileOperationStatus status)
{
    if (handle == context().getCurrentFileHandle()) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onClose(handle, status);
    }
}

void EpmdStateMachine::onRead(uint16_t, EFileOperationStatus, const std::vector<uint8_t>&) {}

void EpmdStateMachine::onWrite(uint16_t handle, EFileOperationStatus status)
{
    if (handle == context().getCurrentFileHandle()) {
        mState->onWrite(handle, status);
    }
}

void EpmdStateMachine::onErase(uint16_t handle, EFileOperationStatus status)
{
    if (handle == context().getCurrentFileHandle()) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onErase(handle, status);
    }
}

void EpmdStateMachine::onVerify(uint16_t handle,
                                EFileOperationStatus status,
                                const file_signature& signature)
{
    if (handle == context().getCurrentFileHandle()) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onVerify(handle, status, signature);
    }
}

void EpmdStateMachine::onSign(uint16_t handle, EFileOperationStatus status)
{
    if (handle == context().getCurrentFileHandle()) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onSign(handle, status);
    }
}

void EpmdStateMachine::onTimeout(uint16_t handle)
{
    if (handle == context().getCurrentFileHandle()) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onTimeout(handle);
    }
}

void EpmdStateMachine::onOpenTimeout(const std::string& path)
{
    if (path == FW_FILE_PATH || path == CFG_FILE_PATH) {
        MLOGI(LogId::EpmdStateMachine_eventReceived,
              (std::string{__func__} + " in state " + mState->getName()).c_str());
        mState->onOpenTimeout(path);
    }
}

void EpmdStateMachine::onRebootError(ERebootError rebootError)
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onRebootError(rebootError);
}

void EpmdStateMachine::onFileClosed()
{
    MLOGI(LogId::EpmdStateMachine_eventReceived,
          (std::string{__func__} + " in state " + mState->getName()).c_str());
    mState->onFileClosed();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
