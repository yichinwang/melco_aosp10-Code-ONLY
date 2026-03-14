/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByPnetVehicleLine.h"
#include "ConfigMsgLoggerWrapper.h"
#include "ConfigPathProviderId.h"
#include "ConfigStateId.h"
#include "PnetVehicleLineConfigPathProvider.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LoadingByPnetVehicleLine::LoadingByPnetVehicleLine(
    IConfigStateMachine& stateMachine,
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

auto LoadingByPnetVehicleLine::enter() -> void
{
    auto pathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByPnetVehicleLine);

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
        mConfigMsgLoggerWrapper.logMsgI(ConfigStateMachine_config_loading_failed,
                                        getName().c_str());
        mConfigMsgLoggerWrapper.setLogEnabled(false);
        mStateMachine.setState(ConfigStateId::ConfiguredSelfReboot);
    }
}

auto LoadingByPnetVehicleLine::getName() const -> std::string { return "LoadingByPnetVehicleLine"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
