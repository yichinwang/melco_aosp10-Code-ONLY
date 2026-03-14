/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrStateMachineExecutor.h"

#include "FdrStateMachine.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

FdrStateMachineExecutor::FdrStateMachineExecutor(common::IExecutor& executor,
                                                 FdrStateMachine& stateMachine)
    : mExecutor{executor}
    , mStateMachine{stateMachine}
{
}

void FdrStateMachineExecutor::onOpen(const std::string& fileName,
                                     EFileOperationStatus status,
                                     uint16_t handle)
{
    mExecutor.execute(
        [this, fileName, status, handle] { mStateMachine.onOpen(fileName, status, handle); });
}

void FdrStateMachineExecutor::onClose(uint16_t handle, EFileOperationStatus status)
{
    mExecutor.execute([this, handle, status] { mStateMachine.onClose(handle, status); });
}

void FdrStateMachineExecutor::onRead(uint16_t handle,
                                     EFileOperationStatus status,
                                     const std::vector<uint8_t>& data)
{
    mExecutor.execute([this, handle, status, data] { mStateMachine.onRead(handle, status, data); });
}

void FdrStateMachineExecutor::onWrite(uint16_t handle, EFileOperationStatus status)
{
    mExecutor.execute([this, handle, status] { mStateMachine.onWrite(handle, status); });
}

void FdrStateMachineExecutor::onTimeout(uint16_t handle)
{
    mExecutor.execute([this, handle] { mStateMachine.onTimeout(handle); });
}

void FdrStateMachineExecutor::onOpenTimeout(const std::string& path)
{
    mExecutor.execute([this, fileName = path] { mStateMachine.onOpenTimeout(fileName); });
}

void FdrStateMachineExecutor::readData(const std::string& fileName, uint32_t expectedSystemLogSize)
{
    mExecutor.execute([this, fileName, expectedSystemLogSize] {
        mStateMachine.readData(fileName, expectedSystemLogSize);
    });
}

void FdrStateMachineExecutor::stopReading()
{
    mExecutor.execute([this] { mStateMachine.stopReading(); });
}

void FdrStateMachineExecutor::onErase(uint16_t, EFileOperationStatus) {}
void FdrStateMachineExecutor::onVerify(uint16_t, EFileOperationStatus, const file_signature&) {}
void FdrStateMachineExecutor::onSign(uint16_t, EFileOperationStatus) {}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
