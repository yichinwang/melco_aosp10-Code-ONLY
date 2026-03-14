/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckStartupResult.h"

#include "EpmdLog.h"
#include "IEpmdFsmContext.h"
#include "IResultNotifier.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

CheckStartupResult::CheckStartupResult(IEpmdStateMachine& stateMachine,
                                       IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mResultNotifier{resultNotifier}
{
}

void CheckStartupResult::onEnter()
{
    if (context().getStartupResult() ==
        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED) {
        context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
        context().setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED);
        transitionTo(EpmdStateId::PrepareUpdate);
    }
    else if (context().getStartupResult() == ECheckStartupResult::BOOTLOADER_IS_CORRUPTED) {
        mResultNotifier.onUpdateResult(EUpdateResult::OTHER_ERROR);
        transitionTo(EpmdStateId::NormalOperation);
    }
    else {
        transitionTo(EpmdStateId::StopDiagRead);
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
