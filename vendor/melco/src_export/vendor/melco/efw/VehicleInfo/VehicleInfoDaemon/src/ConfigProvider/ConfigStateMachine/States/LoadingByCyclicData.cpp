/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingByCyclicData.h"
#include "ConfigMsgLoggerWrapper.h"
#include "ConfigStateId.h"
#include "ProxyConfigId.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LoadingByCyclicData::LoadingByCyclicData(IConfigStateMachine& stateMachine,
                                         ConfigMsgLoggerWrapper& configMsgLoggerWrapper,
                                         IConfigProvider& configProvider,
                                         IConfigPathProviderFactory& configPathProviderFactory,
                                         IFnumStorage& fnumStorage,
                                         IConfigStatusProcessor& configStatusProcessor)
    : ConfigStateBase{stateMachine}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
    , mConfigProvider{configProvider}
    , mConfigPathProviderFactory{configPathProviderFactory}
    , mFnumStorage{fnumStorage}
    , mConfigStatusProcessor{configStatusProcessor}
{
}

auto LoadingByCyclicData::enter() -> void
{
    auto& newProxyConfigId = mStateMachine.getConfigStateContext().getProxyConfigId();
    mConfigMsgLoggerWrapper.logMsgI(LoadingByCyclicData_enter_NewProxyConfigRequested,
                                    newProxyConfigId);

    if (newProxyConfigId.isType4()) {
        if (loadConfig(newProxyConfigId)) {
            mConfigMsgLoggerWrapper.logMsgI(LoadingByCyclicData_enter_ProxyConfigIdUpdated,
                                            newProxyConfigId);

            mFnumStorage.write(newProxyConfigId.getData());
            mStateMachine.getConfigStateContext().setLdtCommunicationRestartRequired();
            mConfigMsgLoggerWrapper.setLogEnabled(true);
            mStateMachine.setState(ConfigStateId::ConfiguredByFnum);
        }
        else {
            mStateMachine.getConfigStateContext().getProxyConfigId().clear();
            mConfigMsgLoggerWrapper.logMsgI(ConfigStateMachine_config_loading_failed,
                                            getName().c_str());
            mConfigMsgLoggerWrapper.setLogEnabled(false);
            mStateMachine.setState(ConfigStateId::ConfiguredSelfReboot);
        }
    }
    else {
        mStateMachine.getConfigStateContext().setLdtCommunicationRestartRequired();
        mStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
    }
}

auto LoadingByCyclicData::getName() const -> std::string { return "LoadingByCyclicData"; }

auto LoadingByCyclicData::loadConfig(const std::string& fnum) const -> bool
{
    bool result{false};
    auto pathProvider = getFnumConfigPathProvider();

    if (pathProvider != nullptr) {
        pathProvider->setFnum(fnum);
        mConfigProvider.getRawConfigProvider().setConfigPathProvider(std::move(pathProvider));

        result = mConfigProvider.load();
        mConfigStatusProcessor.onConfigUpdated();
    }

    return result;
}

auto LoadingByCyclicData::getFnumConfigPathProvider() const
    -> std::unique_ptr<IFnumConfigPathProvider>
{
    std::unique_ptr<IConfigPathProvider> pathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByFnum);

    std::unique_ptr<IFnumConfigPathProvider> fnumPathProvider{
        static_cast<IFnumConfigPathProvider*>(pathProvider.release())};

    return fnumPathProvider;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
