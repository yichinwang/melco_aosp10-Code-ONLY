/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigPathProviderFactory.h"
#include "FnumConfigPathProvider.h"
#include "PnetVehicleLineConfigPathProvider.h"
#include "VehicleInfoDaemonLog.h"
#include "VehicleLineConfigPathProvider.h"
#include "VehicleModelConfigPathProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigPathProviderFactory::ConfigPathProviderFactory(
    IFileSystem& fileSystem,
    IVehicleModelProvider& vehicleModelProvider,
    IVehicleLineProvider& vehicleLineProvider,
    IVehicleLineConfStateChecker& vehicleLineConfStateChecker,
    IConfigPathTypeChecker& configPathTypeChecker,
    ConfigMsgLoggerWrapper& configMsgLoggerWrapper)
    : mConfigPath{"/vendor/etc/vehicleinfo/"}
    , mFileSystem{fileSystem}
    , mVehicleModelProvider{vehicleModelProvider}
    , mVehicleLineProvider{vehicleLineProvider}
    , mVehicleLineConfStateChecker{vehicleLineConfStateChecker}
    , mConfigPathTypeChecker{configPathTypeChecker}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
{
}

auto ConfigPathProviderFactory::makeConfigPathProvider(ConfigPathProviderId providerId) const
    -> std::unique_ptr<IConfigPathProvider>

{
    std::unique_ptr<IConfigPathProvider> provider{nullptr};

    switch (providerId) {
    case ConfigPathProviderId::ByVehicleModel:
        provider = std::make_unique<VehicleModelConfigPathProvider>(
            mFileSystem, mConfigPath, mVehicleModelProvider, mConfigPathTypeChecker,
            mConfigMsgLoggerWrapper);
        break;

    case ConfigPathProviderId::ByVehicleLine:
        provider = std::make_unique<VehicleLineConfigPathProvider>(
            mFileSystem, mConfigPath, mVehicleLineProvider, mVehicleLineConfStateChecker,
            mConfigPathTypeChecker, mConfigMsgLoggerWrapper);
        break;

    case ConfigPathProviderId::ByPnetVehicleLine:
        provider = std::make_unique<PnetVehicleLineConfigPathProvider>(
            mFileSystem, mConfigPath, mVehicleLineProvider, mVehicleLineConfStateChecker,
            mConfigPathTypeChecker, mConfigMsgLoggerWrapper);
        break;

    case ConfigPathProviderId::ByFnum:
        provider = std::make_unique<FnumConfigPathProvider>(
            mFileSystem, mConfigPath, mConfigPathTypeChecker, mConfigMsgLoggerWrapper);
        break;

    default:
        MLOGE(LogFuncId::VID_ERROR, ConfigPathProviderFactory_makeConfigPathProvider_InvalidId,
              static_cast<int>(providerId));

        MLOGE(LogFuncId::VID, ConfigPathProviderFactory_makeConfigPathProvider_InvalidId,
              static_cast<int>(providerId));
        break;
    }

    return provider;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
