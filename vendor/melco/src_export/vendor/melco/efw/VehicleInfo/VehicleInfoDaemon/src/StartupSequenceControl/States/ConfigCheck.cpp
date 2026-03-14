/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigCheck.h"

#include "IConfigValidityChecker.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigCheck::ConfigCheck(IStartupStateMachine& stateMachine,
                         const IStartupStatesFactory& factory,
                         IConfigValidityChecker& configChecker)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mConfigChecker{configChecker}
{
}

auto ConfigCheck::enter() -> void
{
    if (mConfigChecker.isValid()) {
        mStateMachine.setState(
            mFactory.makeStartupState(StartupStateId::InitiatingInfoDataReceive));
    }
    else {
        mStateMachine.setState(mFactory.makeStartupState(StartupStateId::InvalidConfig));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
