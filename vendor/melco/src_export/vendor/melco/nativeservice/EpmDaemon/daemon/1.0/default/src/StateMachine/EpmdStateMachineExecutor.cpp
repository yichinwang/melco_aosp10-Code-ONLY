/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdStateMachineExecutor.h"

#include "EpmdStateMachine.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

EpmdStateMachineExecutor::EpmdStateMachineExecutor(common::IExecutor& executor,
                                                   EpmdStateMachine& stateMachine)
    : mExecutor{executor}
    , mStateMachine{stateMachine}
{
}

void EpmdStateMachineExecutor::onDisconnect()
{
    mExecutor.execute([this] { mStateMachine.onDisconnect(); });
}

void EpmdStateMachineExecutor::onStartUpdate(const std::string& path)
{
    mExecutor.execute([this, path] { mStateMachine.onStartUpdate(path); });
}

void EpmdStateMachineExecutor::onContinueUpdate()
{
    mExecutor.execute([this] { mStateMachine.onContinueUpdate(); });
}

void EpmdStateMachineExecutor::onStopUpdate()
{
    mExecutor.execute([this] { mStateMachine.onStopUpdate(); });
}

void EpmdStateMachineExecutor::onStartupResult(ECheckStartupResult result)
{
    mExecutor.execute([this, result] { mStateMachine.onStartupResult(result); });
}

void EpmdStateMachineExecutor::onStopDiagReadTimeout()
{
    mExecutor.execute([this] { mStateMachine.onStopDiagReadTimeout(); });
}

void EpmdStateMachineExecutor::onOpen(const std::string& path,
                                      EFileOperationStatus status,
                                      uint16_t handle)
{
    mExecutor.execute([this, path, status, handle] { mStateMachine.onOpen(path, status, handle); });
}

void EpmdStateMachineExecutor::onClose(uint16_t handle, EFileOperationStatus status)
{
    mExecutor.execute([this, handle, status] { mStateMachine.onClose(handle, status); });
}

void EpmdStateMachineExecutor::onRead(uint16_t, EFileOperationStatus, const std::vector<uint8_t>&)
{
}

void EpmdStateMachineExecutor::onWrite(uint16_t handle, EFileOperationStatus status)
{
    mExecutor.execute([this, handle, status] { mStateMachine.onWrite(handle, status); });
}

void EpmdStateMachineExecutor::onErase(uint16_t handle, EFileOperationStatus status)
{
    mExecutor.execute([this, handle, status] { mStateMachine.onErase(handle, status); });
}

void EpmdStateMachineExecutor::onVerify(uint16_t handle,
                                        EFileOperationStatus status,
                                        const file_signature& signature)
{
    mExecutor.execute(
        [this, handle, status, signature] { mStateMachine.onVerify(handle, status, signature); });
}

void EpmdStateMachineExecutor::onSign(uint16_t handle, EFileOperationStatus status)
{
    mExecutor.execute([this, handle, status] { mStateMachine.onSign(handle, status); });
}

void EpmdStateMachineExecutor::onTimeout(uint16_t handle)
{
    mExecutor.execute([this, handle] { mStateMachine.onTimeout(handle); });
}

void EpmdStateMachineExecutor::onOpenTimeout(const std::string& path)
{
    mExecutor.execute([this, path] { mStateMachine.onOpenTimeout(path); });
}

void EpmdStateMachineExecutor::onRebootError(ERebootError rebootError)
{
    mExecutor.execute([this, rebootError] { mStateMachine.onRebootError(rebootError); });
}

void EpmdStateMachineExecutor::onFileClosed()
{
    mExecutor.execute([this] { mStateMachine.onFileClosed(); });
}

void EpmdStateMachineExecutor::onUsbConnectionTimeout()
{
    mExecutor.execute([this] { mStateMachine.onUsbConnectionTimeout(); });
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
