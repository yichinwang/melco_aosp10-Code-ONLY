/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootAfterUpdate.h"

#include "Defs.h"
#include "IRebootRequestSender.h"
#include "IResultNotifier.h"

#include "IEpmdFsmContext.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

RebootAfterUpdate::RebootAfterUpdate(IEpmdStateMachine& stateMachine,
                                     IRebootRequestSender& startUpdateRequestSender,
                                     IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mRebootRequestSender{startUpdateRequestSender}
    , mResultNotifier{resultNotifier}
{
}

void RebootAfterUpdate::onEnter() { mRebootRequestSender.sendRebootRequest(FW_FILE_PATH); }

void RebootAfterUpdate::onContinueUpdate()
{
    const auto startupResult = context().getStartupResult();

    if (startupResult == ECheckStartupResult::NO_ERROR_NORMAL_OPERATION) {
        transitionTo(EpmdStateId::OpenFwAfterReboot);
    }
    else {
        MLOGW(LogId::RebootAfterUpdate_onContinueUpdate, toString(startupResult).c_str());

        if (context().getRetry() || startupResult == ECheckStartupResult::BOOTLOADER_IS_CORRUPTED) {
            mResultNotifier.onUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED);
            transitionTo(EpmdStateId::NormalOperation);
        }
        else {
            handleStartupError();
        }
    }
}

void RebootAfterUpdate::handleStartupError()
{
    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_DONE) {
        context().setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    }

    if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_DONE) {
        context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    }

    context().setUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED);
    context().setNextState(EpmdStateId::CheckUpdateRequired);
    transitionTo(EpmdStateId::HwResetAndRetry);
}

void RebootAfterUpdate::onRebootError(ERebootError) { handleStartupError(); }

void RebootAfterUpdate::onUsbConnectionTimeout() { handleStartupError(); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
