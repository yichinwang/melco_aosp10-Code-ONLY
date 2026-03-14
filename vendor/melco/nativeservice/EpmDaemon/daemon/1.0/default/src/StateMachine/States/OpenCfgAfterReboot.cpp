/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenCfgAfterReboot.h"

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

OpenCfgAfterReboot::OpenCfgAfterReboot(IEpmdStateMachine& stateMachine,
                                       IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void OpenCfgAfterReboot::onEnter() { mFileService.open(CFG_FILE_PATH); }

void OpenCfgAfterReboot::onOpen(const std::string& path,
                                EFileOperationStatus status,
                                uint16_t handle)
{
    if (path == CFG_FILE_PATH) {
        if (status == EFileOperationStatus::OK) {
            context().setCurrentFileHandle(handle);
            transitionTo(EpmdStateId::CheckCfgAfterReboot);
        }
        else {
            MLOGW(LogId::OpenCfgAfterReboot_onOpen_openError, toString(status).c_str());
            transitionTo(EpmdStateId::CheckVersionAfterRebootError);
        }
    }
}

// LCOV_EXCL_START
void OpenCfgAfterReboot::onOpenTimeout(const std::string& path)
{
    if (path == CFG_FILE_PATH) {
        MLOGW(LogId::OpenCfgAfterReboot_onOpenTimeout);
        transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout);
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
