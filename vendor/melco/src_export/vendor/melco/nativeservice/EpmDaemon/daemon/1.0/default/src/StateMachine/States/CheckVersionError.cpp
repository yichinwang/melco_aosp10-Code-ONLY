/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckVersionError.h"

#include "IEpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CheckVersionError::CheckVersionError(IEpmdStateMachine& sm)
    : EpmdAbstractState{sm}
{
}

void CheckVersionError::onEnter()
{
    context().setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    transitionTo(EpmdStateId::RebootBootloader);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
