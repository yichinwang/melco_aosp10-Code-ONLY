/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InvalidConfig.h"

#include "IStartupStateMachine.h"
#include "IVpdClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

InvalidConfig::InvalidConfig(IStartupStateMachine& stateMachine, IVpdClient& vpdClient)
    : StartupBaseState{stateMachine}
    , mVpdClient{vpdClient}
{
}

auto InvalidConfig::onAppStop() -> void { mVpdClient.stopProcessingComplete(); }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
