/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFwAfterReboot.h"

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

CloseFwAfterReboot::CloseFwAfterReboot(IEpmdStateMachine& stateMachine,
                                       IEndpointFileService& fileService)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
{
}

void CloseFwAfterReboot::onEnter() { mFileService.close(context().getCurrentFileHandle()); }

void CloseFwAfterReboot::onClose(uint16_t, EFileOperationStatus status)
{
    if (status == EFileOperationStatus::OK) {
        transitionTo(EpmdStateId::OpenCfgAfterReboot);
    }
    else {
        MLOGW(LogId::CloseFwAfterReboot_onClose_closeError, toString(status).c_str());
        transitionTo(EpmdStateId::CheckVersionAfterRebootError);
    }
}

void CloseFwAfterReboot::onTimeout(uint16_t)
{
    transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
