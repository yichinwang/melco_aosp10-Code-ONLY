/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InvalidConfigState.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InvalidConfigState::InvalidConfigState(IConfigStateMachine& stateMachine,
                                       IConfigValiditySetter& configValiditySetter)
    : ConfigStateBase{stateMachine}
    , mConfigValiditySetter{configValiditySetter}
{
}

auto InvalidConfigState::enter() -> void
{
    MLOGE(LogFuncId::VID_ERROR, ConfigStateMachine_enter, getName().c_str());
    MLOGE(LogFuncId::VID, ConfigStateMachine_enter, getName().c_str());

    mConfigValiditySetter.markInvalid();
}

auto InvalidConfigState::getName() const -> std::string { return "InvalidConfigState"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
