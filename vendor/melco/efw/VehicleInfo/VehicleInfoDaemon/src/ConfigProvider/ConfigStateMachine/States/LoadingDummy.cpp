/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingDummy.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LoadingDummy::LoadingDummy(IConfigStateMachine& sm,
                           IConfigProvider& configProvider,
                           IConfigStatusProcessor& configStatusProcessor)
    : ConfigStateBase{sm}
    , mConfigProvider{configProvider}
    , mConfigStatusProcessor{configStatusProcessor}
{
}

void LoadingDummy::enter()
{
    mConfigProvider.loadDummy();
    mConfigStatusProcessor.onConfigUpdated();
    mStateMachine.getConfigStateContext().setLdtCommunicationRestartRequired();
    mStateMachine.setState(ConfigStateId::ConfiguredDummy);
}

std::string LoadingDummy::getName() const { return "LoadingDummy"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
