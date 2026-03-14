/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WriteOperationFailed.h"

#include "IEpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

WriteOperationFailed::WriteOperationFailed(IEpmdStateMachine& stateMachine)
    : EpmdAbstractState{stateMachine}
{
}

void WriteOperationFailed::onEnter()
{
    context().setNextState(EpmdStateId::CheckUpdateRequired);

    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        context().setUpdateResult(EUpdateResult::WRITE_FW_FAILED);
    }
    else if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        context().setUpdateResult(EUpdateResult::WRITE_CFG_FAILED);
    }

    transitionTo(EpmdStateId::SwRebootAndRetry);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
