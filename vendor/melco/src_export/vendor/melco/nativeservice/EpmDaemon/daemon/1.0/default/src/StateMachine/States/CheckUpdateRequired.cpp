/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckUpdateRequired.h"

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

CheckUpdateRequired::CheckUpdateRequired(IEpmdStateMachine& stateMachine,
                                         IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mResultNotifier{resultNotifier}
{
}

void CheckUpdateRequired::onEnter()
{
    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED ||
        context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        transitionTo(EpmdStateId::RebootBootloader);
    }
    else {
        mResultNotifier.onUpdateResult(EUpdateResult::NO_ERROR);
        transitionTo(EpmdStateId::NormalOperation);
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
