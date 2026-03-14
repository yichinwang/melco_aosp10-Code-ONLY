/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredSelfReboot.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfiguredSelfReboot::ConfiguredSelfReboot(IConfigStateMachine& sm,
                                           ISelfRebootRequester& selfRebootRequester)
    : ConfigStateBase{sm}
    , mSelfRebootRequester{selfRebootRequester}
{
}

void ConfiguredSelfReboot::enter() { mSelfRebootRequester.requestSelfReboot(); }

std::string ConfiguredSelfReboot::getName() const { return "ConfiguredSelfReboot"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
