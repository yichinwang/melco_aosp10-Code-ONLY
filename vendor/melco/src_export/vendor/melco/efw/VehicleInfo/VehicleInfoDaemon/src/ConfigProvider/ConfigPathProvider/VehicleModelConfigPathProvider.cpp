/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleModelConfigPathProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

/*
 * Trim all space characters before and after vehicle model name
 * in order to prevent attept to open unexistent config file
 */
static inline void trim(std::string& s)
{
    s.erase(s.begin(), std::find_if(s.begin(), s.end(), [](char ch) { return !std::isspace(ch); }));
    s.erase(std::find_if(s.rbegin(), s.rend(), [](char ch) { return !std::isspace(ch); }).base(),
            s.end());
}

// Due to problems with Android build system, a filename must not contain spaces.
static inline void replace_spaces(std::string& s) { std::replace(s.begin(), s.end(), ' ', '_'); }

// Some Vehicle Models contain slash. Replace with underscore
static inline void replace_slashes(std::string& s) { std::replace(s.begin(), s.end(), '/', '_'); }

VehicleModelConfigPathProvider::VehicleModelConfigPathProvider(
    IFileSystem& fileSystem,
    const std::string& configPath,
    IVehicleModelProvider& vehicleModelProvider,
    IConfigPathTypeChecker& configPathTypeChecker,
    ConfigMsgLoggerWrapper& configMsgLoggerWrapper)
    : mFileSystem{fileSystem}
    , mConfigPath{configPath}
    , mVehicleModelProvider{vehicleModelProvider}
    , mConfigPathTypeChecker{configPathTypeChecker}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
{
    mVehicleModel = mVehicleModelProvider.getVehicleModel();
    trim(mVehicleModel);
    replace_spaces(mVehicleModel);
    replace_slashes(mVehicleModel);
}

auto VehicleModelConfigPathProvider::getRxConfigPath() const -> std::string
{
    std::string rxConfigPath;

    if (!mVehicleModel.empty()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto rxConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return !mConfigPathTypeChecker.isVehicleLineConfigFile(fileName) &&
                       !mConfigPathTypeChecker.isPnetVehicleLineConfigFile(fileName) &&
                       mConfigPathTypeChecker.isRxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForVehicleModel(fileName, mVehicleModel);
            });

        if (rxConfigIt != configFileNames.cend()) {
            rxConfigPath = mConfigPath + *rxConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(VehicleModelConfigPathProvider_getRxConfigPath,
                                    rxConfigPath.c_str());

    return rxConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto VehicleModelConfigPathProvider::getTxConfigPath() const -> std::string
{
    std::string txConfigPath;

    if (!mVehicleModel.empty()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto txConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return !mConfigPathTypeChecker.isVehicleLineConfigFile(fileName) &&
                       !mConfigPathTypeChecker.isPnetVehicleLineConfigFile(fileName) &&
                       mConfigPathTypeChecker.isTxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForVehicleModel(fileName, mVehicleModel);
            });

        if (txConfigIt != configFileNames.cend()) {
            txConfigPath = mConfigPath + *txConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(VehicleModelConfigPathProvider_getTxConfigPath,
                                    txConfigPath.c_str());

    return txConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
