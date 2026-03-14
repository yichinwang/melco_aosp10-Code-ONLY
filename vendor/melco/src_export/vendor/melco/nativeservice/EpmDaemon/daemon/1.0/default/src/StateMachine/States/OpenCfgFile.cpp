/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenCfgFile.h"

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

OpenCfgFile::OpenCfgFile(IEpmdStateMachine& stateMachine, IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void OpenCfgFile::onEnter() { mFileService.open(CFG_FILE_PATH); }

void OpenCfgFile::onOpen(const std::string& path, EFileOperationStatus status, uint16_t handle)
{
    if (path == CFG_FILE_PATH) {
        if (status == EFileOperationStatus::OK) {
            context().setCurrentFileHandle(handle);
            transitionTo(EpmdStateId::CheckCfgVersion);
        }
        else {
            MLOGW(LogId::OpenCfgFile_onOpen_openError, toString(status).c_str());
            transitionTo(EpmdStateId::CheckVersionError);
        }
    }
}

// LCOV_EXCL_START
void OpenCfgFile::onOpenTimeout(const std::string& path)
{
    if (path == CFG_FILE_PATH) {
        MLOGW(LogId::OpenCfgFile_onOpenTimeout);
        transitionTo(EpmdStateId::CheckVersionTimeout);
    }
}
// LCOV_EXCL_STOP

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
