/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotifyUpdateResult.h"

#include "IResultNotifier.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

NotifyUpdateResult::NotifyUpdateResult(IEpmdStateMachine& stateMachine,
                                       IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mResultNotifier{resultNotifier}
{
}

void NotifyUpdateResult::onEnter()
{
    mResultNotifier.onUpdateResult(EUpdateResult::NO_ERROR);
    transitionTo(EpmdStateId::NormalOperation);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
