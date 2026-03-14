/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FnumConfigPathProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

FnumConfigPathProvider::FnumConfigPathProvider(IFileSystem& fileSystem,
                                               const std::string& configPath,
                                               IConfigPathTypeChecker& configPathTypeChecker,
                                               ConfigMsgLoggerWrapper& configMsgLoggerWrapper)
    : mFileSystem{fileSystem}
    , mConfigPath{configPath}
    , mConfigPathTypeChecker{configPathTypeChecker}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
{
}

auto FnumConfigPathProvider::getRxConfigPath() const -> std::string
{
    std::string rxConfigPath;

    if (!mFnum.empty()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto rxConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return mConfigPathTypeChecker.isRxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForFnum(fileName, mFnum);
            });

        if (rxConfigIt != configFileNames.cend()) {
            rxConfigPath = mConfigPath + *rxConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(FnumConfigPathProvider_getRxConfigPath, rxConfigPath.c_str());

    return rxConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto FnumConfigPathProvider::getTxConfigPath() const -> std::string
{
    std::string txConfigPath;

    if (!mFnum.empty()) {
        const auto& configFileNames = mFileSystem.listDirContent(mConfigPath);

        const auto txConfigIt = std::find_if(
            configFileNames.cbegin(), configFileNames.cend(), [this](const std::string& fileName) {
                return mConfigPathTypeChecker.isTxConfigFile(fileName) &&
                       mConfigPathTypeChecker.isConfigFileForFnum(fileName, mFnum);
            });

        if (txConfigIt != configFileNames.cend()) {
            txConfigPath = mConfigPath + *txConfigIt;
        }
    }

    mConfigMsgLoggerWrapper.logMsgD(FnumConfigPathProvider_getTxConfigPath, txConfigPath.c_str());

    return txConfigPath;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto FnumConfigPathProvider::setFnum(const std::string& fnum) -> void { mFnum = fnum; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
