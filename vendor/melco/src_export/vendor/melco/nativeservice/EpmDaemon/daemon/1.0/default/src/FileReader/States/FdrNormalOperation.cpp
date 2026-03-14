/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrNormalOperation.h"

#include "Defs.h"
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

FdrNormalOperation::FdrNormalOperation(IFdrStateMachine& sm)
    : FdrAbstractState{sm}
{
}

void FdrNormalOperation::onEnter()
{
    context().setCurrentFileName("");
    context().setCurrentHandle(INVALID_HANDLE);
}

void FdrNormalOperation::readData(const std::string& fileName, uint32_t systemLogSize)
{
    context().setCurrentFileName(fileName);
    context().setSystemLogSize(systemLogSize);
    transitionTo(FdrStateId::OpenFile);
}

void FdrNormalOperation::stopReading() { transitionTo(FdrStateId::NotifyCloseResult); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
