/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckVersionTimeout.h"

#include "IEpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CheckVersionTimeout::CheckVersionTimeout(IEpmdStateMachine& sm)
    : EpmdAbstractState{sm}
{
}

void CheckVersionTimeout::onEnter()
{
    context().setNextState(EpmdStateId::OpenFwFile);
    context().setUpdateResult(EUpdateResult::CHECK_VERSION_FAILED);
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
