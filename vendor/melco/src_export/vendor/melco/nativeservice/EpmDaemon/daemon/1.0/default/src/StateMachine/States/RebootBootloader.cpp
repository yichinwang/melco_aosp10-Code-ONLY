/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootBootloader.h"

#include "Defs.h"
#include "IRebootRequestSender.h"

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

RebootBootloader::RebootBootloader(IEpmdStateMachine& stateMachine,
                                   IRebootRequestSender& startUpdateRequestSender)
    : EpmdAbstractState{stateMachine}
    , mRebootRequestSender{startUpdateRequestSender}
{
}

void RebootBootloader::onEnter() { mRebootRequestSender.sendRebootRequest(BOOTLOADER_FILE_PATH); }

void RebootBootloader::onContinueUpdate()
{
    const auto startupResult = context().getStartupResult();

    if (startupResult == ECheckStartupResult::NO_ERROR_UNDER_UPDATE) {
        transitionTo(EpmdStateId::PrepareUpdate);
    }
    else {
        MLOGW(LogId::RebootBootloader_onContinueUpdate, toString(startupResult).c_str());
        handleRebootError();
        if (startupResult == ECheckStartupResult::BOOTLOADER_IS_CORRUPTED) {
            transitionTo(EpmdStateId::HwResetAndRetry);
        }
        else {
            transitionTo(EpmdStateId::SwRebootAndRetry);
        }
    }
}

void RebootBootloader::onRebootError(ERebootError)
{
    handleRebootError();
    transitionTo(EpmdStateId::HwResetAndRetry);
}

void RebootBootloader::handleRebootError()
{
    context().setNextState(EpmdStateId::CheckUpdateRequired);
    context().setUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED);
}

void RebootBootloader::onUsbConnectionTimeout()
{
    handleRebootError();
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
