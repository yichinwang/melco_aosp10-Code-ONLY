/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFwFile.h"

#include "IEndpointFileService.h"
#include "IEpmdFsmContext.h"

#include "Defs.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CloseFwFile::CloseFwFile(IEpmdStateMachine& stateMachine, IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void CloseFwFile::onEnter() { mFileService.close(context().getCurrentFileHandle()); }

void CloseFwFile::onClose(uint16_t, EFileOperationStatus status)
{
    if (status == EFileOperationStatus::OK) {
        context().setCurrentFileHandle(INVALID_HANDLE);
        transitionTo(EpmdStateId::OpenCfgFile);
    }
    else {
        MLOGW(LogId::CloseFwFile_onClose_closeError, toString(status).c_str());
        transitionTo(EpmdStateId::CheckVersionError);
    }
}

void CloseFwFile::onTimeout(uint16_t) { transitionTo(EpmdStateId::CheckVersionTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
