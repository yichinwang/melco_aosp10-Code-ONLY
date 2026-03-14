/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EraseFile.h"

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

EraseFile::EraseFile(IEpmdStateMachine& stateMachine, IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void EraseFile::onEnter() { mFileService.erase(context().getCurrentFileHandle()); }

void EraseFile::onErase(uint16_t, EFileOperationStatus status)
{
    if (status == EFileOperationStatus::OK) {
        transitionTo(EpmdStateId::WriteFile);
    }
    else {
        MLOGW(LogId::EraseFile_onErase_eraseError, toString(status).c_str());
        transitionTo(EpmdStateId::WriteOperationFailed);
    }
}

void EraseFile::onTimeout(uint16_t) { transitionTo(EpmdStateId::WriteOperationTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
