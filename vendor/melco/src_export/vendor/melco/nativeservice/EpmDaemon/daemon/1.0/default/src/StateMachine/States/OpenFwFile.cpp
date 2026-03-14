/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFwFile.h"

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

OpenFwFile::OpenFwFile(IEpmdStateMachine& stateMachine, IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void OpenFwFile::onEnter() { mFileService.open(FW_FILE_PATH); }

void OpenFwFile::onOpen(const std::string& path, EFileOperationStatus status, uint16_t handle)
{
    if (path == FW_FILE_PATH) {
        if (status == EFileOperationStatus::OK) {
            context().setCurrentFileHandle(handle);
            transitionTo(EpmdStateId::CheckFwVersion);
        }
        else {
            MLOGW(LogId::OpenFwFile_onOpen_openError, toString(status).c_str());
            transitionTo(EpmdStateId::CheckVersionError);
        }
    }
}

// LCOV_EXCL_START
void OpenFwFile::onOpenTimeout(const std::string& path)
{
    if (path == FW_FILE_PATH) {
        MLOGW(LogId::OpenFwFile_onOpenTimeout);
        transitionTo(EpmdStateId::CheckVersionTimeout);
    }
}
// LCOV_EXCL_START

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
