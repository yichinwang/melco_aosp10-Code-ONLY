/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HwResetAndRetry.h"

#include "IEndpointPowerControl.h"
#include "IResultNotifier.h"

#include "IEpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

HwResetAndRetry::HwResetAndRetry(IEpmdStateMachine& stateMachine,
                                 IEndpointPowerControl& endpointPowerControl,
                                 IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mEndpointPowerControl{endpointPowerControl}
    , mResultNotifier{resultNotifier}
{
}

void HwResetAndRetry::onEnter()
{
    if (!context().getRetry()) {
        context().setRetry(true);
        updateFileState();
        mEndpointPowerControl.resetEndpoint();
        mResultNotifier.onHwResetRequested();
    }
    else {
        mResultNotifier.onUpdateResult(context().getUpdateResult());
        transitionTo(EpmdStateId::NormalOperation);
    }
}

void HwResetAndRetry::onContinueUpdate()
{
    const auto startupResult = context().getStartupResult();

    if (startupResult == ECheckStartupResult::BOOTLOADER_IS_CORRUPTED) {
        // We should never get here because in a case of BOOTLOADER_IS_CORRUPTED EPMS doesn't
        // continue update.
    }
    else {
        transitionTo(context().getNextState());
    }
}

void HwResetAndRetry::updateFileState()
{
    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_DONE) {
        context().setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    }

    if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_DONE) {
        context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    }
}

void HwResetAndRetry::onUsbConnectionTimeout()
{
    mResultNotifier.onUpdateResult(context().getUpdateResult());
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
