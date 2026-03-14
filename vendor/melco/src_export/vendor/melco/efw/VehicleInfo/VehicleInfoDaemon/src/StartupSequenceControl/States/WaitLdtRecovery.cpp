/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitLdtRecovery.h"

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

WaitLdtRecovery::WaitLdtRecovery(IStartupStateMachine& stateMachine,
                                 const IStartupStatesFactory& factory,
                                 ITimerCtrl& startupTimerCtrl,
                                 ICounter& ldtRecoveryCounter,
                                 ISelfRebootRequester& selfRebootRequester)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mStartupTimerCtrl{startupTimerCtrl}
    , mLdtRecoveryCounter{ldtRecoveryCounter}
    , mSelfRebootRequester{selfRebootRequester}
{
}

void WaitLdtRecovery::enter()
{
    const int failThreshold = 3;

    mStartupTimerCtrl.startTimer(TimerId::WaitForLdtRecovery);
    ++mLdtRecoveryCounter;
    if (mLdtRecoveryCounter.getCount() == failThreshold) {
        MLOGW(LogFuncId::VID,
              LogId::WaitLdtRecovery_enter_fail_threshold_reached_LdtRecoveryCounter,
              mLdtRecoveryCounter.getCount());
        mSelfRebootRequester.requestSelfReboot();
    }
}

auto WaitLdtRecovery::onAppStop() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopping));
}

void WaitLdtRecovery::onCyclicDataReceive()
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Started));
}

void WaitLdtRecovery::onTimeout(const TimerId timerId)
{
    if (timerId == TimerId::WaitForLdtRecovery) {
        mStateMachine.setState(
            mFactory.makeStartupState(StartupStateId::PrepareToRestoreLdtCommunication));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
