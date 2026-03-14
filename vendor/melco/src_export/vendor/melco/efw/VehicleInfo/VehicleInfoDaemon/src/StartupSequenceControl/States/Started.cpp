/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Started.h"

#include "Counter.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "ITimerCtrl.h"
#include "StartupStateId.h"

#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

Started::Started(IStartupStateMachine& stateMachine,
                 const IStartupStatesFactory& factory,
                 ITimerCtrl& startupTimerCtrl,
                 ICounter& ldtRecoveryCounter)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mStartupTimerCtrl{startupTimerCtrl}
    , mLdtRecoveryCounter{ldtRecoveryCounter}
{
}

void Started::enter() { mLdtRecoveryCounter.resetCount(); }

auto Started::onAppStop() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopping));
}

auto Started::onFailEvent() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::InitiatingInfoDataReceive));
}

void Started::onCyclicDataReceive()
{
    mStartupTimerCtrl.resetTimer(TimerId::WaitForCyclicDataRecv);
}

void Started::onTimeout(const TimerId timerId)
{
    if (timerId == TimerId::WaitForCyclicDataRecv) {
        mStateMachine.setState(
            mFactory.makeStartupState(StartupStateId::PrepareToRestoreLdtCommunication));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
