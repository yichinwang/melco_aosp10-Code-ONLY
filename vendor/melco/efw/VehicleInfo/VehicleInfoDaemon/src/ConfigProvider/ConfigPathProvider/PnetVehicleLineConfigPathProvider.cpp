/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PnetVehicleLineConfigPathProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

PnetVehicleLineConfigPathProvider::PnetVehicleLineConfigPathProvider(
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

auto PnetVehicleLineConfigPathProvider::getRxConfigPath() const -> std::string
{
    std::string rxConfigPath;

    if (mVehicleLineConfStateChecker.isValidPnetVehicleLineConfig()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto rxConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return mConfigPathTypeChecker.isPnetVehicleLineConfigFile(fileName) &&
                       mConfigPathTypeChecker.isRxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForVehicleModel(
                           fileName, mVehicleLineProvider.getPnetVehicleLine());
            });

        if (rxConfigIt != configFileNames.cend()) {
            rxConfigPath = mConfigPath + *rxConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(PnetVehicleLineConfigPathProvider_getRxConfigPath,
                                    rxConfigPath.c_str());

    return rxConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto PnetVehicleLineConfigPathProvider::getTxConfigPath() const -> std::string
{
    std::string txConfigPath;

    if (mVehicleLineConfStateChecker.isValidPnetVehicleLineConfig()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto txConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return mConfigPathTypeChecker.isPnetVehicleLineConfigFile(fileName) &&
                       mConfigPathTypeChecker.isTxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForVehicleModel(
                           fileName, mVehicleLineProvider.getPnetVehicleLine());
            });

        if (txConfigIt != configFileNames.cend()) {
            txConfigPath = mConfigPath + *txConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(PnetVehicleLineConfigPathProvider_getTxConfigPath,
                                    txConfigPath.c_str());

    return txConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
