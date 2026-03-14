/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByVehicleModel.h"
#include "ConfigPathProviderId.h"
#include "ConfigStateId.h"
#include "IConfigMsgLoggerWrapper.h"
#include "VehicleModelConfigPathProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LoadingByVehicleModel::LoadingByVehicleModel(IConfigStateMachine& stateMachine,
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

auto LoadingByVehicleModel::enter() -> void
{
    auto pathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByVehicleModel);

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
        mStateMachine.setState(ConfigStateId::LoadingByVehicleLine);
    }
}

auto LoadingByVehicleModel::getName() const -> std::string { return "LoadingByVehicleModel"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
