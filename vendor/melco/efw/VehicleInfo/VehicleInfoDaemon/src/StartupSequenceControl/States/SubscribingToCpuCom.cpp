/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscribingToCpuCom.h"

#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "IVehicleInfoStateSubscription.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

SubscribingToCpuCom::SubscribingToCpuCom(IStartupStateMachine& stateMachine,
                                         const IStartupStatesFactory& factory,
                                         IVehicleInfoStateSubscription& infoStateSubscription,
                                         IVehicleInfoResponseListener& infoStateListener)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mInfoStateSubscription{infoStateSubscription}
    , mInfoStateListener{infoStateListener}
{
}

auto SubscribingToCpuCom::enter() -> void
{
    mInfoStateSubscription.subscribe(mInfoStateListener);

    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::ConfigCheck));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
