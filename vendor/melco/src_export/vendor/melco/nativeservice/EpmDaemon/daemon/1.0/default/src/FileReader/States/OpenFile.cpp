/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFile.h"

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

OpenFile::OpenFile(IFdrStateMachine& sm, IEndpointFileService& fileService)
    : FdrAbstractState{sm}
    , mEndpointFileService{fileService}
{
}

void OpenFile::onEnter() { mEndpointFileService.open(context().getCurrentFileName()); }

void OpenFile::onOpen(const std::string& fileName, EFileOperationStatus status, uint16_t handle)
{
    if (EFileOperationStatus::OK == status) {
        MLOGI(LogId::OpenFile_onOpen, handle, fileName.c_str());
        context().setCurrentHandle(handle);
        transitionTo(FdrStateId::ReadData);
    }
    else {
        MLOGW(LogId::OpenFile_onOpen_Failure,
              (toString(status) + "; FileName: " + fileName).c_str());
        transitionTo(FdrStateId::NormalOperation);
    }
}

void OpenFile::onOpenTimeout(const std::string& fileName)
{
    MLOGW(LogId::OpenFile_onOpen_Timeout, fileName.c_str());
    transitionTo(FdrStateId::NormalOperation);
}

void OpenFile::stopReading() { transitionTo(FdrStateId::OpenFileImmediateClose); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
