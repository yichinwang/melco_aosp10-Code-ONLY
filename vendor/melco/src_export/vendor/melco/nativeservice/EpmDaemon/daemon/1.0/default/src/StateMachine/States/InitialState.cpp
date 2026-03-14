/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialState.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

InitialState::InitialState(IEpmdStateMachine& stateMachine)
    : EpmdAbstractState{stateMachine}
{
}

void InitialState::onStartupResult(ECheckStartupResult startupResult)
{
    if (startupResult != ECheckStartupResult::BOOTLOADER_IS_CORRUPTED) {
        transitionTo(EpmdStateId::NormalOperation);
    }
    else {
        MLOGW(LogId::InitialState_onStartupResult_startupResultFalse);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
