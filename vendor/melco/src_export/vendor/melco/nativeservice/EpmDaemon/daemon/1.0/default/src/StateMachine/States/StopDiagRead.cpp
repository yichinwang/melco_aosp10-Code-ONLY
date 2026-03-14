/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StopDiagRead.h"

#include "EpmdLog.h"
#include "IEpmdFsmContext.h"
#include "IReadDiagnosisInformationController.h"
#include "IResultNotifier.h"
#include "ITimer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr std::chrono::seconds RESPONSE_TIMEOUT{10};

StopDiagRead::StopDiagRead(IEpmdStateMachine& stateMachine,
                           IReadDiagnosisInformationController& readDiagnosisInformationController,
                           ITimer& timer)
    : EpmdAbstractState{stateMachine}
    , mReadDiagnosisInformationController{readDiagnosisInformationController}
    , mTimer{timer}
{
}

void StopDiagRead::onEnter()
{
    mTimer.start(RESPONSE_TIMEOUT);

    mReadDiagnosisInformationController.stop();
}

void StopDiagRead::onFileClosed()
{
    mTimer.stop();
    transitionTo(EpmdStateId::OpenFwFile);
}

void StopDiagRead::onStopDiagReadTimeout()
{
    context().setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    context().setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED);
    transitionTo(EpmdStateId::CheckUpdateRequired);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
