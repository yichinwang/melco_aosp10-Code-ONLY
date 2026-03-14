/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoadingBySavedFnum.h"
#include "ConfigMsgLoggerWrapper.h"
#include "ConfigPathProviderId.h"
#include "ConfigStateId.h"
#include "Formater.h"
#include "IConfigProvider.h"
#include "IFnumConfigPathProvider.h"
#include "ProxyConfigId.h"
#include "StringFormater.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LoadingBySavedFnum::LoadingBySavedFnum(IConfigStateMachine& stateMachine,
                                       IConfigProvider& configProvider,
                                       IConfigPathProviderFactory& configPathProviderFactory,
                                       IFnumStorage& fnumStorage,
                                       IConfigStatusProcessor& configStatusProcessor)
    : ConfigStateBase{stateMachine}
    , mConfigProvider{configProvider}
    , mConfigPathProviderFactory{configPathProviderFactory}
    , mFnumStorage{fnumStorage}
    , mConfigStatusProcessor{configStatusProcessor}
{
}

auto LoadingBySavedFnum::enter() -> void
{
    ProxyConfigId proxyConfigId{mFnumStorage.read()};

    if (proxyConfigId.isType4()) {
        auto fnum{
            common::convertToUpper(common::formatCollection(proxyConfigId.getData(), true, true))};
        MLOGD(LogFuncId::VID, LoadingBySavedFnum_enter_LoadedFnum, fnum);

        std::unique_ptr<IFnumConfigPathProvider> pathProvider{static_cast<IFnumConfigPathProvider*>(
            mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByFnum)
                .release())};

        pathProvider->setFnum(fnum);
        mConfigProvider.getRawConfigProvider().setConfigPathProvider(std::move(pathProvider));

        auto res = mConfigProvider.load();
        mConfigStatusProcessor.onConfigUpdated();
        if (res) {
            mStateMachine.getConfigStateContext().setProxyConfigId(proxyConfigId);
        }

        mStateMachine.setState(ConfigStateId::ConfiguredSelfReboot);
    }
    else {
        mStateMachine.getConfigStateContext().setSelfRebootRequired();
        mStateMachine.setState(ConfigStateId::LoadingByVehicleModel);
    }
}

auto LoadingBySavedFnum::getName() const -> std::string { return "LoadingBySavedFnum"; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
