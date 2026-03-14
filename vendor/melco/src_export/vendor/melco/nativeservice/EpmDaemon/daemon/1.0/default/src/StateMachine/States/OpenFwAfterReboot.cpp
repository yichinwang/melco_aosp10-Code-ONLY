/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFwAfterReboot.h"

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

OpenFwAfterReboot::OpenFwAfterReboot(IEpmdStateMachine& stateMachine,
                                     IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void OpenFwAfterReboot::onEnter() { mFileService.open(FW_FILE_PATH); }

void OpenFwAfterReboot::onOpen(const std::string& path,
                               EFileOperationStatus status,
                               uint16_t handle)
{
    if (path == FW_FILE_PATH) {
        if (status == EFileOperationStatus::OK) {
            context().setCurrentFileHandle(handle);
            transitionTo(EpmdStateId::CheckFwAfterReboot);
        }
        else {
            MLOGW(LogId::OpenFwAfterReboot_onOpen_openError, toString(status).c_str());
            transitionTo(EpmdStateId::CheckVersionAfterRebootError);
        }
    }
}

// LCOV_EXCL_START
void OpenFwAfterReboot::onOpenTimeout(const std::string& path)
{
    if (path == FW_FILE_PATH) {
        MLOGW(LogId::OpenFwAfterReboot_onOpenTimeout);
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
