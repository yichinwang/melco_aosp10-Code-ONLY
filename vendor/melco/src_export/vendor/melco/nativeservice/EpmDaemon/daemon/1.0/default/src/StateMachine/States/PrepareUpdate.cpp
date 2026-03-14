/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PrepareUpdate.h"

#include "IEndpointFileService.h"

#include "IEpmdFsmContext.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

PrepareUpdate::PrepareUpdate(IEpmdStateMachine& stateMachine,
                             IEndpointFileService& endpointFileService)
    : EpmdAbstractState{stateMachine}
    , mEndpointFileService{endpointFileService}
{
}

void PrepareUpdate::onEnter()
{
    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        mEndpointFileService.open(FW_FILE_PATH);
    }
    else if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        mEndpointFileService.open(CFG_FILE_PATH);
    }
    else {
        // we should never get here
    }
}

void PrepareUpdate::onOpen(const std::string&, EFileOperationStatus status, uint16_t handle)
{
    if (status == EFileOperationStatus::OK) {
        context().setCurrentFileHandle(handle);
        transitionTo(EpmdStateId::EraseFile);
    }
    else {
        MLOGW(LogId::PrepareUpdate_onOpen_openError, toString(status).c_str());
        transitionTo(EpmdStateId::WriteOperationFailed);
    }
}

void PrepareUpdate::onOpenTimeout(const std::string& path)
{
    MLOGW(LogId::PrepareUpdate_OnOpenTimeout, path);
    transitionTo(EpmdStateId::WriteOperationTimeout);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
