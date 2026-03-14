/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FwSignatureVerifier.h"

#include "IEndpointFileService.h"
#include "IEpmdInternalEventListener.h"
#include "IResultNotifier.h"

#include "Defs.h"
#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

FwSignatureVerifier::FwSignatureVerifier(IEndpointFileService& fileService,
                                         IResultNotifier& notifier,
                                         IEpmdInternalEventListener& listener)
    : mHandle{INVALID_HANDLE}
    , mSentRequest{ESentRequest::NO_REQUEST_IN_PROGRESS}
    , mCheckStartupResult{ECheckStartupResult::NO_ERROR_NORMAL_OPERATION}
    , mEndpointFileService{fileService}
    , mResultNotifier{notifier}
    , mEpmdInternalEventListener{listener}
{
}

void FwSignatureVerifier::verifySignature(bool isVerificationNeeded,
                                          ECheckStartupResult startupResult)
{
    if (isVerificationNeeded) {
        mSentRequest = ESentRequest::OPEN;
        mEndpointFileService.open(FW_FILE_PATH);
    }
    else {
        notifyListeners(startupResult);
    }
}

void FwSignatureVerifier::onOpen(const std::string& path,
                                 EFileOperationStatus status,
                                 uint16_t handle)
{
    if (path == FW_FILE_PATH && mSentRequest == ESentRequest::OPEN) {
        if (status == EFileOperationStatus::OK) {
            MLOGI(LogId::FwSignatureVerifier_onOpen_success, handle);
            mHandle = handle;
            mSentRequest = ESentRequest::VERIFY;
            mEndpointFileService.verify(handle);
        }
        else {
            MLOGW(LogId::FwSignatureVerifier_onOpen_failure, handle);
            if (handle != INVALID_HANDLE) {
                mSentRequest = ESentRequest::CLOSE;
                mEndpointFileService.close(handle);
            }
            else {
                mSentRequest = ESentRequest::NO_REQUEST_IN_PROGRESS;
            }
            notifyListeners(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED);
        }
    }
}

void FwSignatureVerifier::onVerify(uint16_t handle,
                                   EFileOperationStatus status,
                                   const file_signature& signature)
{
    if (handle == mHandle && mSentRequest == ESentRequest::VERIFY) {
        if (status == EFileOperationStatus::OK && signature != INVALID_SIGNATURE) {
            mCheckStartupResult = ECheckStartupResult::NO_ERROR_UNDER_UPDATE;
        }
        else {
            mCheckStartupResult = ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED;
        }
        mSentRequest = ESentRequest::CLOSE;
        mEndpointFileService.close(handle);
        notifyListeners(mCheckStartupResult);
    }
}

void FwSignatureVerifier::onTimeout(uint16_t handle)
{
    if (mHandle == handle && mSentRequest != ESentRequest::NO_REQUEST_IN_PROGRESS) {
        switch (mSentRequest) {
        case ESentRequest::VERIFY:
            MLOGW(LogId::FwSignatureVerifier_onTimeout_verify, handle);
            mSentRequest = ESentRequest::CLOSE;
            mEndpointFileService.close(handle);
            notifyListeners(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED);
            break;
        case ESentRequest::CLOSE:
            MLOGW(LogId::FwSignatureVerifier_onTimeout_close, handle);
            mSentRequest = ESentRequest::NO_REQUEST_IN_PROGRESS;
            mHandle = INVALID_HANDLE;
            break;
        default:
            break;
        }
    }
}

void FwSignatureVerifier::onOpenTimeout(const std::string& path)
{
    if (path == FW_FILE_PATH && mSentRequest == ESentRequest::OPEN) {
        MLOGW(LogId::FwSignatureVerifier_onOpenTimeout, "FwSignatureVerifier::onOpenTimeout");
        notifyListeners(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED);
        mSentRequest = ESentRequest::NO_REQUEST_IN_PROGRESS;
        mHandle = INVALID_HANDLE;
    }
}

void FwSignatureVerifier::onClose(uint16_t handle, EFileOperationStatus status)
{
    if (mHandle == handle && mSentRequest == ESentRequest::CLOSE) {
        MLOGI(LogId::FwSignatureVerifier_onClose, handle, toString(status));
        mSentRequest = ESentRequest::NO_REQUEST_IN_PROGRESS;
        mHandle = INVALID_HANDLE;
    }
}

void FwSignatureVerifier::notifyListeners(ECheckStartupResult startupResult)
{
    mResultNotifier.onCheckStartupResult(startupResult, false);
    mEpmdInternalEventListener.onStartupResult(startupResult);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
