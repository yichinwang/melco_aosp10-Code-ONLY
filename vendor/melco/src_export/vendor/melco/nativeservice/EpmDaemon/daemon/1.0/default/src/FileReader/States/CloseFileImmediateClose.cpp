/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFileImmediateClose.h"

#include "IFdrStateMachine.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CloseFileImmediateClose::CloseFileImmediateClose(IFdrStateMachine& sm)
    : FdrAbstractState{sm}
{
}

void CloseFileImmediateClose::onClose(uint16_t handle, EFileOperationStatus status)
{
    MLOGI(LogId::CloseFileImmediateClose_onClose, handle, toString(status).c_str());
    transitionTo(FdrStateId::NotifyCloseResult);
}

void CloseFileImmediateClose::onTimeout(uint16_t handle)
{
    MLOGW(LogId::CloseFileImmediateClose_onTimeout, handle);
    transitionTo(FdrStateId::NotifyCloseResult);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
