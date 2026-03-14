/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckVersionAfterRebootTimeout.h"

#include "IEpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CheckVersionAfterRebootTimeout::CheckVersionAfterRebootTimeout(IEpmdStateMachine& sm)
    : EpmdAbstractState{sm}
{
}

void CheckVersionAfterRebootTimeout::onEnter()
{
    context().setNextState(EpmdStateId::CheckUpdateRequired);
    context().setUpdateResult(EUpdateResult::VERSION_IS_NOT_MATCH);
    transitionTo(EpmdStateId::HwResetAndRetry);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
