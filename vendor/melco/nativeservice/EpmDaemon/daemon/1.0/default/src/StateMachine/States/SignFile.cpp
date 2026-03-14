/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignFile.h"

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

SignFile::SignFile(IEpmdStateMachine& stateMachine,
                   IEndpointFileService& fileService,
                   ISignatureFileReader& SignatureFileReader)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
    , mSignatureFileReader{SignatureFileReader}
{
}

void SignFile::onEnter()
{
    file_signature signature;

    if (context().getFwUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        signature = mSignatureFileReader.readFwSignature();
    }
    else if (context().getCfgUpdateState() == EFileUpdateState::UPDATE_REQUIRED) {
        signature = mSignatureFileReader.readCfgSignature();
    }
    else {
        // we should never get here
    }

    mFileService.sign(context().getCurrentFileHandle(), signature);
}

void SignFile::onSign(uint16_t, EFileOperationStatus status)
{
    if (status == EFileOperationStatus::OK) {
        transitionTo(EpmdStateId::VerifyFile);
    }
    else {
        MLOGW(LogId::SignFile_onSign_signError, toString(status).c_str());
        transitionTo(EpmdStateId::WriteOperationFailed);
    }
}

void SignFile::onTimeout(uint16_t) { transitionTo(EpmdStateId::WriteOperationTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
