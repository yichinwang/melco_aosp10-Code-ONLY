/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckAllFilesUpdated.h"

#include "IEpmdFsmContext.h"

#include "Defs.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CheckAllFilesUpdated::CheckAllFilesUpdated(IEpmdStateMachine& stateMachine)
    : EpmdAbstractState{stateMachine}
{
}

void CheckAllFilesUpdated::onEnter()
{
    context().setCurrentFileHandle(INVALID_HANDLE);

    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        context().setFwUpdateState(EFileUpdateState::UPDATE_DONE);
    }
    else if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        context().setCfgUpdateState(EFileUpdateState::UPDATE_DONE);
    }

    if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        transitionTo(EpmdStateId::PrepareUpdate);
    }
    else {
        transitionTo(EpmdStateId::RebootAfterUpdate);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
