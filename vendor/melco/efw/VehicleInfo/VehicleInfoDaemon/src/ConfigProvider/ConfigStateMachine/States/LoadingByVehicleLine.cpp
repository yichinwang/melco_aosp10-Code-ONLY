/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByVehicleLine.h"
#include "ConfigMsgLoggerWrapper.h"
#include "ConfigPathProviderId.h"
#include "ConfigStateId.h"
#include "VehicleLineConfigPathProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LoadingByVehicleLine::LoadingByVehicleLine(IConfigStateMachine& stateMachine,
                                           ConfigMsgLoggerWrapper& configMsgLoggerWrapper,
                                           IConfigProvider& configProvider,
                                           IConfigPathProviderFactory& configPathProviderFactory,
                                           IConfigStatusProcessor& configStatusProcessor)
    : ConfigStateBase{stateMachine}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
    , mConfigProvider{configProvider}
    , mConfigPathProviderFactory{configPathProviderFactory}
    , mConfigStatusProcessor{configStatusProcessor}
{
}

auto LoadingByVehicleLine::enter() -> void
{
    auto pathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByVehicleLine);

    mConfigProvider.getRawConfigProvider().setConfigPathProvider(std::move(pathProvider));

    auto res = mConfigProvider.load();
    mConfigStatusProcessor.onConfigUpdated();
    if (res) {
        auto& context = mStateMachine.getConfigStateContext();
        context.getProxyConfigId().clear();
        mConfigMsgLoggerWrapper.setLogEnabled(true);
        if (context.isSelfRebootRequired()) {
            mStateMachine.setState(ConfigStateId::ConfiguredSelfReboot);
        }
        else {
            mStateMachine.setState(ConfigStateId::ConfiguredByVehicleModelOrLine);
        }
    }
    else {
        mStateMachine.setState(ConfigStateId::LoadingByPnetVehicleLine);
    }
}

auto LoadingByVehicleLine::getName() const -> std::string { return "LoadingByVehicleLine"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
