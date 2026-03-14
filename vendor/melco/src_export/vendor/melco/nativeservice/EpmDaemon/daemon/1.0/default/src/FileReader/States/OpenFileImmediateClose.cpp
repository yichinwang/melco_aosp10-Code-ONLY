/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFileImmediateClose.h"

#include "IEndpointFileService.h"
#include "IFdrStateMachine.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

OpenFileImmediateClose::OpenFileImmediateClose(IFdrStateMachine& sm,
                                               IEndpointFileService& fileService)
    : FdrAbstractState{sm}
    , mEndpointFileService{fileService}
{
}

void OpenFileImmediateClose::onOpen(const std::string&,
                                    EFileOperationStatus status,
                                    uint16_t handle)
{
    MLOGI(LogId::OpenFileImmediateClose_onOpen, handle, toString(status).c_str());
    if (EFileOperationStatus::OK == status || EFileOperationStatus::ALREADY_OPEN == status) {
        mEndpointFileService.close(handle);
        transitionTo(FdrStateId::CloseFileImmediateClose);
    }
    else {
        transitionTo(FdrStateId::NotifyCloseResult);
    }
}

void OpenFileImmediateClose::onOpenTimeout(const std::string& fileName)
{
    MLOGW(LogId::OpenFileImmediateClose_onOpenTimeout, fileName.c_str());
    transitionTo(FdrStateId::NotifyCloseResult);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
