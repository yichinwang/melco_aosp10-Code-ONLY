/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PrepareToRestoreLdtCommunication.h"

#include "ILdtControl.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "ITimerCtrl.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

PrepareToRestoreLdtCommunication::PrepareToRestoreLdtCommunication(
    IStartupStateMachine& stateMachine,
    const IStartupStatesFactory& factory,
    ITimerCtrl& startupTimerCtrl,
    ILdtControl& ldtControl)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mStartupTimerCtrl{startupTimerCtrl}
    , mLdtControl{ldtControl}
{
}

void PrepareToRestoreLdtCommunication::enter()
{
    mLdtControl.cyclicDataReceiveStopNotify();
    mStartupTimerCtrl.startTimer(TimerId::WaitBeforeRestoreLdtCommunication);
}

auto PrepareToRestoreLdtCommunication::onAppStop() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Stopped));
}

void PrepareToRestoreLdtCommunication::onTimeout(const TimerId timerId)
{
    if (timerId == TimerId::WaitBeforeRestoreLdtCommunication) {
        mStateMachine.setState(mFactory.makeStartupState(StartupStateId::RequestingInfoData));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
