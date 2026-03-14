/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadMetaInfoResponseListener.h"

#include "Defs.h"
#include "EpmdLog.h"
#include "IFwSignatureVerifier.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

ReadMetaInfoResponseListener::ReadMetaInfoResponseListener(IFwSignatureVerifier& verifier)
    : mFwSignatureVerifier{verifier}
{
}

void ReadMetaInfoResponseListener::onReadMetaInfoResponse(uint16_t sequenceId,
                                                          const FwVersion& fwVersion)
{
    ECheckStartupResult checkStartupResult;
    bool verificationNeeded{false};

    if (fwVersion.activeExcecutable == FW_FILE_PATH) {
        checkStartupResult = ECheckStartupResult::NO_ERROR_NORMAL_OPERATION;
    }
    else if (fwVersion.activeExcecutable == BOOTLOADER_FILE_PATH) {
        if ((!fwVersion.main.empty()) && (!fwVersion.configuration.empty())) {
            checkStartupResult = ECheckStartupResult::NO_ERROR_UNDER_UPDATE;
            verificationNeeded = true;
        }
        else {
            checkStartupResult = ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED;
        }
    }
    else {
        checkStartupResult = ECheckStartupResult::BOOTLOADER_IS_CORRUPTED;
    }

    MLOGI(LogId::ReadMetaInfoResponseListener_onReadMetaInfoResponse, sequenceId,
          toString(checkStartupResult));
    mFwSignatureVerifier.verifySignature(verificationNeeded, checkStartupResult);
}

void ReadMetaInfoResponseListener::onReadMetaInfoTimeout(uint16_t sequenceId)
{
    MLOGW(LogId::ReadMetaInfoResponseListener_onReadMetaInfoTimeout, sequenceId);
    mFwSignatureVerifier.verifySignature(false, ECheckStartupResult::BOOTLOADER_IS_CORRUPTED);
}

void ReadMetaInfoResponseListener::onReadMetaInfoError(EErrorCode code, uint16_t sequenceId)
{
    MLOGW(LogId::ReadMetaInfoResponseListener_onReadMetaInfoError, sequenceId,
          static_cast<uint8_t>(code));
    mFwSignatureVerifier.verifySignature(false, ECheckStartupResult::BOOTLOADER_IS_CORRUPTED);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
