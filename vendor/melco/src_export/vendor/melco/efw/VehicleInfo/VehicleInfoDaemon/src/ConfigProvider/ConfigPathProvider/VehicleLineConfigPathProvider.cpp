/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleLineConfigPathProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

VehicleLineConfigPathProvider::VehicleLineConfigPathProvider(
    IFileSystem& fileSystem,
    const std::string& configPath,
    IVehicleLineProvider& vehicleLineProvider,
    IVehicleLineConfStateChecker& vehicleLineConfStateChecker,
    IConfigPathTypeChecker& configPathTypeChecker,
    ConfigMsgLoggerWrapper& configMsgLoggerWrapper)
    : mFileSystem{fileSystem}
    , mConfigPath{configPath}
    , mVehicleLineProvider{vehicleLineProvider}
    , mVehicleLineConfStateChecker{vehicleLineConfStateChecker}
    , mConfigPathTypeChecker{configPathTypeChecker}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
{
}

auto VehicleLineConfigPathProvider::getRxConfigPath() const -> std::string
{
    std::string rxConfigPath;

    if (mVehicleLineConfStateChecker.isValidVehicleLineConfig()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto rxConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return mConfigPathTypeChecker.isVehicleLineConfigFile(fileName) &&
                       mConfigPathTypeChecker.isRxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForVehicleModel(
                           fileName, mVehicleLineProvider.getVehicleLine());
            });

        if (rxConfigIt != configFileNames.cend()) {
            rxConfigPath = mConfigPath + *rxConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(VehicleLineConfigPathProvider_getRxConfigPath,
                                    rxConfigPath.c_str());

    return rxConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto VehicleLineConfigPathProvider::getTxConfigPath() const -> std::string
{
    std::string txConfigPath;

    if (mVehicleLineConfStateChecker.isValidVehicleLineConfig()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto txConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return mConfigPathTypeChecker.isVehicleLineConfigFile(fileName) &&
                       mConfigPathTypeChecker.isTxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForVehicleModel(
                           fileName, mVehicleLineProvider.getVehicleLine());
            });

        if (txConfigIt != configFileNames.cend()) {
            txConfigPath = mConfigPath + *txConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(VehicleLineConfigPathProvider_getTxConfigPath,
                                    txConfigPath.c_str());

    return txConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
