/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SwRebootAndRetry.h"

#include "Defs.h"
#include "IRebootRequestSender.h"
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

SwRebootAndRetry::SwRebootAndRetry(IEpmdStateMachine& stateMachine,
                                   IRebootRequestSender& rebootRequestSender,
                                   IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mRebootRequestSender{rebootRequestSender}
    , mResultNotifier{resultNotifier}
{
}

void SwRebootAndRetry::onEnter()
{
    if (!context().getRetry()) {
        context().setRetry(true);
        updateFileState();
        mRebootRequestSender.sendRebootRequest(BOOTLOADER_FILE_PATH);
    }
    else {
        context().setRetry(false);
        mResultNotifier.onUpdateResult(context().getUpdateResult());
        transitionTo(EpmdStateId::NormalOperation);
    }
}

void SwRebootAndRetry::onContinueUpdate()
{
    if (context().getStartupResult() != ECheckStartupResult::BOOTLOADER_IS_CORRUPTED) {
        transitionTo(context().getNextState());
    }
    else {
        handleRebootError();
    }
}

void SwRebootAndRetry::onRebootError(ERebootError) { handleRebootError(); }

void SwRebootAndRetry::updateFileState()
{
    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_DONE) {
        context().setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    }

    if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_DONE) {
        context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    }
}

void SwRebootAndRetry::handleRebootError()
{
    context().setRetry(false);
    // state transition after HwReset is CheckUpdateRequired -> RebootBootloader
    // because there is no guarantee that endpoint will be in bootloader state after
    // HW reset, so we always perform reboot to bootloader after HW reset
    context().setNextState(EpmdStateId::CheckUpdateRequired);
    transitionTo(EpmdStateId::HwResetAndRetry);
}

void SwRebootAndRetry::onUsbConnectionTimeout() { handleRebootError(); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
