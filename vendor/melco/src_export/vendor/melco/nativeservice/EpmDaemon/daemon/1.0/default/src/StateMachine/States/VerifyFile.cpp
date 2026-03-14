/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VerifyFile.h"

#include "IEndpointFileService.h"
#include "IEpmdFsmContext.h"
#include "ISignatureFileReader.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

VerifyFile::VerifyFile(IEpmdStateMachine& stateMachine,
                       IEndpointFileService& fileService,
                       ISignatureFileReader& SignatureFileReader)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
    , mSignatureFileReader{SignatureFileReader}
{
}

void VerifyFile::onEnter() { mFileService.verify(context().getCurrentFileHandle()); }

void VerifyFile::onVerify(uint16_t, EFileOperationStatus status, const file_signature& signature)
{
    if (status == EFileOperationStatus::OK) {
        file_signature updateFileSignature;

        if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
            updateFileSignature = mSignatureFileReader.readFwSignature();
        }
        else if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
            updateFileSignature = mSignatureFileReader.readCfgSignature();
        }
        else {
            // we should never get here
            return;
        }

        if (signature == updateFileSignature) {
            transitionTo(EpmdStateId::CloseFile);
        }
        else {
            MLOGW(LogId::VerifyFile_onVerify_signatureMismatch);
            transitionTo(EpmdStateId::WriteOperationFailed);
        }
    }
    else {
        MLOGW(LogId::VerifyFile_onVerify_verifyError, toString(status).c_str());
        transitionTo(EpmdStateId::WriteOperationFailed);
    }
}

void VerifyFile::onTimeout(uint16_t) { transitionTo(EpmdStateId::WriteOperationTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
