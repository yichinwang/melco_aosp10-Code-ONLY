/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InfoDataRequestDenied.h"

#include "ICounter.h"
#include "ISelfRebootRequester.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "ITimerCtrl.h"
#include "StartupStateId.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InfoDataRequestDenied::InfoDataRequestDenied(IStartupStateMachine& stateMachine,
                                             const IStartupStatesFactory& factory,
                                             ITimerCtrl& startupTimerCtrl,
                                             ICounter& vehicleInfoRecoveryCounter,
                                             ISelfRebootRequester& selfRebootRequester)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mStartupTimerCtrl{startupTimerCtrl}
    , mVehicleInfoRecoveryCounter{vehicleInfoRecoveryCounter}
    , mSelfRebootRequester{selfRebootRequester}
{
}

auto InfoDataRequestDenied::enter() -> void
{
    const int failThreshold{3};

    if (mVehicleInfoRecoveryCounter.getCount() < failThreshold) {
        mStartupTimerCtrl.startTimer(TimerId::WaitBeforeRepeatInfoStateDataRequest);
    }
    else {
        MLOGW(
            LogFuncId::VID,
            LogId::InfoDataRequestDenied_enter_Receive_Vehicle_Info_State_Data_request_failed_times,
            static_cast<int32_t>(mVehicleInfoRecoveryCounter.getCount()));

        mSelfRebootRequester.requestSelfReboot();
    }
}

auto InfoDataRequestDenied::onTimeout(const TimerId timerId) -> void
{
    if (timerId == TimerId::WaitBeforeRepeatInfoStateDataRequest) {
        mStateMachine.setState(
            mFactory.makeStartupState(StartupStateId::InitiatingInfoDataReceive));
    }
}

auto InfoDataRequestDenied::onAppStop() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopped));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
