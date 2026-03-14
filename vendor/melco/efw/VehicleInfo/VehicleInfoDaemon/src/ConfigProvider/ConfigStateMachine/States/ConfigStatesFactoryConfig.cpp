/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStatesFactoryConfig.h"

#include "ConfiguredByFnum.h"
#include "ConfiguredByVehicleModelOrLine.h"
#include "ConfiguredDummy.h"
#include "ConfiguredSelfReboot.h"
#include "InitialConfigState.h"
#include "InvalidConfigState.h"
#include "LoadingByCyclicData.h"
#include "LoadingByPnetVehicleLine.h"
#include "LoadingBySavedFnum.h"
#include "LoadingByVehicleLine.h"
#include "LoadingByVehicleModel.h"
#include "LoadingDummy.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigStatesFactoryConfig::ConfigStatesFactoryConfig(
    ConfigStatesFactory& configStatesFactory,
    IConfigProvider& configProvider,
    IConfigPathProviderFactory& configPathProviderFactory,
    IFnumStorage& fnumStorage,
    ILdtCommunicationRestartHandler& ldtCommunicationRestartHandler,
    IConfigStatusProcessor& configStatusProcessor,
    ConfigMsgLoggerWrapper& configMsgLoggerWrapper,
    ITimerCtrl& timerCtrl,
    ISelfRebootRequester& selfRebootRequester)
    : mConfigStatesFactory{configStatesFactory}
    , mConfigProvider{configProvider}
    , mConfigPathProviderFactory{configPathProviderFactory}
    , mFnumStorage{fnumStorage}
    , mLdtCommunicationRestartHandler{ldtCommunicationRestartHandler}
    , mConfigStatusProcessor{configStatusProcessor}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
    , mTimerCtrl{timerCtrl}
    , mSelfRebootRequester{selfRebootRequester}
{
}

void ConfigStatesFactoryConfig::doConfig()
{
    mConfigStatesFactory.addCreator(ConfigStateId::InitialState, [](auto& stateMachine) {
        return std::make_unique<InitialConfigState>(stateMachine);
    });

    mConfigStatesFactory.addCreator(ConfigStateId::LoadingDummy, [this](auto& stateMachine) {
        return std::make_unique<LoadingDummy>(stateMachine, mConfigProvider, mConfigStatusProcessor);
    });

    mConfigStatesFactory.addCreator(ConfigStateId::ConfiguredDummy, [this](auto& stateMachine) {
        return std::make_unique<ConfiguredDummy>(stateMachine, mLdtCommunicationRestartHandler,
                                                 mTimerCtrl);
    });

    mConfigStatesFactory.addCreator(ConfigStateId::LoadingBySavedFnum, [this](auto& stateMachine) {
        return std::make_unique<LoadingBySavedFnum>(stateMachine, mConfigProvider,
                                                    mConfigPathProviderFactory, mFnumStorage,
                                                    mConfigStatusProcessor);
    });

    mConfigStatesFactory.addCreator(ConfigStateId::LoadingByVehicleModel,
                                    [this](auto& stateMachine) {
                                        return std::make_unique<LoadingByVehicleModel>(
                                            stateMachine, mConfigMsgLoggerWrapper, mConfigProvider,
                                            mConfigPathProviderFactory, mConfigStatusProcessor);
                                    });

    mConfigStatesFactory.addCreator(ConfigStateId::LoadingByVehicleLine,
                                    [this](auto& stateMachine) {
                                        return std::make_unique<LoadingByVehicleLine>(
                                            stateMachine, mConfigMsgLoggerWrapper, mConfigProvider,
                                            mConfigPathProviderFactory, mConfigStatusProcessor);
                                    });

    mConfigStatesFactory.addCreator(ConfigStateId::LoadingByPnetVehicleLine,
                                    [this](auto& stateMachine) {
                                        return std::make_unique<LoadingByPnetVehicleLine>(
                                            stateMachine, mConfigMsgLoggerWrapper, mConfigProvider,
                                            mConfigPathProviderFactory, mConfigStatusProcessor);
                                    });

    mConfigStatesFactory.addCreator(ConfigStateId::LoadingByCyclicData, [this](auto& stateMachine) {
        return std::make_unique<LoadingByCyclicData>(stateMachine, mConfigMsgLoggerWrapper,
                                                     mConfigProvider, mConfigPathProviderFactory,
                                                     mFnumStorage, mConfigStatusProcessor);
    });

    mConfigStatesFactory.addCreator(ConfigStateId::ConfiguredByFnum, [this](auto& stateMachine) {
        return std::make_unique<ConfiguredByFnum>(stateMachine, mLdtCommunicationRestartHandler);
    });

    mConfigStatesFactory.addCreator(ConfigStateId::ConfiguredByVehicleModelOrLine,
                                    [this](auto& stateMachine) {
                                        return std::make_unique<ConfiguredByVehicleModelOrLine>(
                                            stateMachine, mLdtCommunicationRestartHandler);
                                    });

    mConfigStatesFactory.addCreator(
        ConfigStateId::ConfiguredSelfReboot, [this](auto& stateMachine) {
            return std::make_unique<ConfiguredSelfReboot>(stateMachine, mSelfRebootRequester);
        });

    mConfigStatesFactory.addCreator(ConfigStateId::InvalidConfig, [this](auto& stateMachine) {
        return std::make_unique<InvalidConfigState>(stateMachine,
                                                    mConfigProvider.getConfigValiditySetter());
    });
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
