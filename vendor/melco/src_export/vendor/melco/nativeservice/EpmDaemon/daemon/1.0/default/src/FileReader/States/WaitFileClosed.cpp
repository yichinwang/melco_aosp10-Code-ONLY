/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitFileClosed.h"

#include "IEndpointFileService.h"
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

WaitFileClosed::WaitFileClosed(IFdrStateMachine& sm)
    : FdrAbstractState{sm}
{
}

void WaitFileClosed::onClose(uint16_t handle, EFileOperationStatus status)
{
    MLOGI(LogId::WaitFileClosed_onClose, handle, toString(status).c_str());
    transitionTo(FdrStateId::NormalOperation);
}

void WaitFileClosed::onTimeout(uint16_t handle)
{
    MLOGW(LogId::WaitFileClosed_onTimeout, handle);
    transitionTo(FdrStateId::NormalOperation);
}

void WaitFileClosed::stopReading() { transitionTo(FdrStateId::CloseFileImmediateClose); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
