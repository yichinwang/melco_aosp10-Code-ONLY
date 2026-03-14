/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFile.h"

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

CloseFile::CloseFile(IEpmdStateMachine& stateMachine, IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void CloseFile::onEnter() { mFileService.close(context().getCurrentFileHandle()); }

void CloseFile::onClose(uint16_t, EFileOperationStatus status)
{
    if (status == EFileOperationStatus::OK) {
        transitionTo(EpmdStateId::CheckAllFilesUpdated);
    }
    else {
        MLOGW(LogId::CloseFile_onClose_closeError, toString(status).c_str());
        transitionTo(EpmdStateId::WriteOperationFailed);
    }
}

void CloseFile::onTimeout(uint16_t) { transitionTo(EpmdStateId::WriteOperationTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
