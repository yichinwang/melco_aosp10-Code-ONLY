/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckCfgAfterReboot.h"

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

CheckCfgAfterReboot::CheckCfgAfterReboot(IEpmdStateMachine& stateMachine,
                                         IEndpointFileService& fileService,
                                         ISignatureFileReader& SignatureFileReader)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
    , mSignatureFileReader{SignatureFileReader}
{
}

void CheckCfgAfterReboot::onEnter() { mFileService.verify(context().getCurrentFileHandle()); }

void CheckCfgAfterReboot::onVerify(uint16_t,
                                   EFileOperationStatus status,
                                   const file_signature& signature)
{
    if (status == EFileOperationStatus::OK) {
        const auto updateFileSignature = mSignatureFileReader.readCfgSignature();
        if (signature == updateFileSignature) {
            transitionTo(EpmdStateId::CloseCfgAfterReboot);
        }
        else {
            MLOGW(LogId::CheckCfgAfterReboot_onVerify_signatureMismatch);
            transitionTo(EpmdStateId::CheckVersionAfterRebootError);
        }
    }
    else {
        MLOGW(LogId::CheckCfgAfterReboot_onVerify_verifyError, toString(status).c_str());
        transitionTo(EpmdStateId::CheckVersionAfterRebootError);
    }
}

void CheckCfgAfterReboot::onTimeout(uint16_t)
{
    transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
