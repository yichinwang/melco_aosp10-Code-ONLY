/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Stopped.h"

#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "IVpdClient.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

Stopped::Stopped(IStartupStateMachine& stateMachine,
                 const IStartupStatesFactory& factory,
                 IVpdClient& vpdClient)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mVpdClient{vpdClient}
{
}

auto Stopped::enter() -> void { mVpdClient.stopProcessingComplete(); }

auto Stopped::onAppResume() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::InitiatingInfoDataReceive));
}

auto Stopped::onAppRestart() -> void
{
    mStateMachine.setState(mFactory.makeStartupState(StartupStateId::InitiatingInfoDataReceive));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
