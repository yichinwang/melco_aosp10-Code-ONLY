/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckCfgVersion.h"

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

CheckCfgVersion::CheckCfgVersion(IEpmdStateMachine& stateMachine,
                                 IEndpointFileService& fileService,
                                 ISignatureFileReader& SignatureFileReader)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
    , mSignatureFileReader{SignatureFileReader}
{
}

void CheckCfgVersion::onEnter() { mFileService.verify(context().getCurrentFileHandle()); }

void CheckCfgVersion::onVerify(uint16_t,
                               EFileOperationStatus status,
                               const file_signature& signature)
{
    if (status == EFileOperationStatus::OK) {
        const auto updateFileSignature = mSignatureFileReader.readCfgSignature();
        if (signature != updateFileSignature) {
            context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
        }
        else {
            MLOGI(LogId::CheckCfgVersion_onVerify_Signatures_equal);
        }
        transitionTo(EpmdStateId::CloseCfgFile);
    }
    else {
        MLOGW(LogId::CheckCfgVersion_onVerify_verifyError, toString(status).c_str());
        transitionTo(EpmdStateId::CheckVersionError);
    }
}

void CheckCfgVersion::onTimeout(uint16_t) { transitionTo(EpmdStateId::CheckVersionTimeout); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
