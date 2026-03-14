/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitiatingInfoDataReceive.h"

#include "ICounter.h"
#include "ISelfRebootRequester.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "ITimerCtrl.h"
#include "IVehicleInfoRequest.h"
#include "StartupStateId.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InitiatingInfoDataReceive::InitiatingInfoDataReceive(IStartupStateMachine& stateMachine,
                                                     const IStartupStatesFactory& factory,
                                                     ITimerCtrl& startupTimerCtrl,
                                                     IVehicleInfoRequest& vehicleInfoRequest,
                                                     ICounter& vehicleInfoRecoveryCounter,
                                                     ISelfRebootRequester& selfRebootRequester)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mStartupTimerCtrl{startupTimerCtrl}
    , mVehicleInfoRequest{vehicleInfoRequest}
    , mVehicleInfoRecoveryCounter{vehicleInfoRecoveryCounter}
    , mSelfRebootRequester{selfRebootRequester}
    , mInfoDataReceiveRecoveryCounter{0}
{
}

auto InitiatingInfoDataReceive::enter() -> void
{
    mInfoDataReceiveRecoveryCounter = 0;
    sendVehicleInfoStateDataRequest();
}

auto InitiatingInfoDataReceive::vehicleInfoStateDataResponse(const bool requestResult) -> void
{
    if (requestResult) {
        mVehicleInfoRecoveryCounter.resetCount();
        mStateMachine.setState(mFactory.makeStartupState(StartupStateId::RequestingInfoData));
    }
    else {
        ++mVehicleInfoRecoveryCounter;
        mStateMachine.setState(mFactory.makeStartupState(StartupStateId::InfoDataRequestDenied));
    }
}

auto InitiatingInfoDataReceive::onAppStop() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopped));
}

auto InitiatingInfoDataReceive::onTimeout(const TimerId timerId) -> void
{
    if (timerId == TimerId::WaitBeforeResendReceiveStartRequest) {
        const int failThreshold{4};

        if (mInfoDataReceiveRecoveryCounter < failThreshold) {
            sendVehicleInfoStateDataRequest();
        }
        else {
            MLOGW(LogFuncId::VID, LogId::InitiatingInfoDataReceive_enter_fail_threshold,
                  failThreshold);

            mSelfRebootRequester.requestSelfReboot();
        }
    }
}

auto InitiatingInfoDataReceive::sendVehicleInfoStateDataRequest() -> void
{
    mVehicleInfoRequest.vehicleInfoStateDataRequest();
    mStartupTimerCtrl.startTimer(TimerId::WaitBeforeResendReceiveStartRequest);
    ++mInfoDataReceiveRecoveryCounter;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
