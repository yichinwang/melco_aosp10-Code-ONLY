/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadDataImmediateClose.h"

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

ReadDataImmediateClose::ReadDataImmediateClose(IFdrStateMachine& sm,
                                               IEndpointFileService& endpointFileService)
    : FdrAbstractState{sm}
    , mEndpointFileService{endpointFileService}
{
}

void ReadDataImmediateClose::onRead(uint16_t,
                                    EFileOperationStatus status,
                                    const std::vector<uint8_t>&)
{
    MLOGI(LogId::ReadDataImmediateClose_onRead, toString(status).c_str());
    mEndpointFileService.close(context().getCurrentHandle());
    transitionTo(FdrStateId::CloseFileImmediateClose);
}

void ReadDataImmediateClose::onTimeout(uint16_t handle)
{
    MLOGW(LogId::ReadDataImmediateClose_onTimeout, handle);
    mEndpointFileService.close(context().getCurrentHandle());
    transitionTo(FdrStateId::CloseFileImmediateClose);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
