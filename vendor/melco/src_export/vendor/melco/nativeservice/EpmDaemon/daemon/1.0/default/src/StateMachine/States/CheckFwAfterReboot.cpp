/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckFwAfterReboot.h"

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

CheckFwAfterReboot::CheckFwAfterReboot(IEpmdStateMachine& stateMachine,
                                       IEndpointFileService& fileService,
                                       ISignatureFileReader& SignatureFileReader)
    : EpmdAbstractState{stateMachine}
    , mFileService{fileService}
    , mSignatureFileReader{SignatureFileReader}
{
}

void CheckFwAfterReboot::onEnter() { mFileService.verify(context().getCurrentFileHandle()); }

void CheckFwAfterReboot::onVerify(uint16_t,
                                  EFileOperationStatus status,
                                  const file_signature& signature)
{
    if (status == EFileOperationStatus::OK) {
        const auto updateFileSignature = mSignatureFileReader.readFwSignature();
        if (signature == updateFileSignature) {
            transitionTo(EpmdStateId::CloseFwAfterReboot);
        }
        else {
            MLOGW(LogId::CheckFwAfterReboot_onVerify_signatureMismatch);
            transitionTo(EpmdStateId::CheckVersionAfterRebootError);
        }
    }
    else {
        MLOGW(LogId::CheckFwAfterReboot_onVerify_verifyError, toString(status).c_str());
        transitionTo(EpmdStateId::CheckVersionAfterRebootError);
    }
}

void CheckFwAfterReboot::onTimeout(uint16_t)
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
