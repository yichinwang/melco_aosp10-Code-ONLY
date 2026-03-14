/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ImplDataManager.h"
#include "Error.h"
#include "FileSys.h"
#include "Log.h"
#include "libVehicleConfigInternal.h"

#include <fcntl.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using common::MLOGI;
using common::MLOGW;

std::unique_ptr<IDataManager> IDataManager::create(std::shared_ptr<IFileSys> fileSys,
                                                   const std::string& confPath,
                                                   const std::string& defConfPath)
{
    return std::make_unique<ImplDataManager>(std::move(fileSys), confPath, defConfPath);
}

ImplDataManager::ImplDataManager(std::shared_ptr<IFileSys> fileSys,
                                 const std::string& confPath,
                                 const std::string& defConfPath)
    : BaseDataManager(fileSys, confPath, defConfPath)
{
}

bool ImplDataManager::getSize(const std::string& key, KeyType type, size_t& value) const
{
    std::string path;
    bool isOk = false;

    if (getPathForRead(key, type, path)) {
        if (fileSys()->size(path, value)) {
            isOk = true;
        }
        else {
            MLOGW(common::FunctionID::vc_daemon, LogID::GetSizeError, fileSys()->errCode(),
                  key.c_str());
        }
    }

    return isOk;
}

bool ImplDataManager::getData(const std::string& key,
                              KeyType type,
                              std::vector<uint8_t>& data) const
{
    std::string path;
    bool isOk = false;
    size_t len = 0;

    if (getPathForRead(key, type, path)) {
        if (fileSys()->size(path, len) && fileSys()->read(path, data, len)) {
            isOk = true;
        }
        else {
            MLOGW(common::FunctionID::vc_daemon, LogID::GetDataError, fileSys()->errCode(),
                  key.c_str());
        }
    }

    return isOk;
}

bool ImplDataManager::getAllKeys(std::vector<KeyInfo>& keys) const
{
    std::vector<std::string> defConfFiles;
    bool isOk = fileSys()->getDirFileList(getDefConfPath(), defConfFiles);
    if (isOk) {
        std::vector<std::string> confFiles;
        isOk = fileSys()->getDirFileList(getConfPath(), confFiles);
        if (isOk) {
            confFiles.insert(confFiles.end(), defConfFiles.begin(), defConfFiles.end());
            std::sort(confFiles.begin(), confFiles.end());
            auto newEnd = std::unique(confFiles.begin(), confFiles.end());
            confFiles.erase(newEnd, confFiles.end());
            for (auto&& filePath : confFiles) {
                size_t fileExtPos = filePath.find_last_of(".");
                if (fileExtPos != std::string::npos) {
                    std::string typeExt = filePath.substr(fileExtPos);
                    std::string key = filePath.substr(0, fileExtPos);
                    std::replace(key.begin(), key.end(), '/', '.');
                    KeyType type = getTypeByExt(typeExt);

                    if (type != KeyType::Undefined) {
                        keys.push_back({std::move(key), type});
                    }
                }
            }
        }
        else {
            MLOGW(common::FunctionID::vc_daemon, LogID::GetAllKeysError, fileSys()->errCode());
        }
    }
    else {
        MLOGW(common::FunctionID::vc_daemon, LogID::GetAllKeysError, fileSys()->errCode());
    }

    return isOk;
}

bool ImplDataManager::setData(const std::string& key,
                              KeyType type,
                              const std::vector<uint8_t>& data) const
{
    std::string path;
    bool isOk = false;
    if (getPathForWrite(key, type, path) && prepareDirs(path)) {
        if (fileSys()->write(path, data)) {
            isOk = true;
        }
        else {
            MLOGW(common::FunctionID::vc_daemon, LogID::SetDataError, fileSys()->errCode(),
                  key.c_str());
        }
    }

    return isOk;
}

bool ImplDataManager::initializeAllConfig() const
{
    bool isOk = fileSys()->cleanDir(getConfPath());
    if (!isOk) {
        MLOGW(common::FunctionID::vc_daemon, LogID::InitAllConfigsError, fileSys()->errCode());
    }

    return isOk;
}

bool ImplDataManager::prepareDirs(const std::string& path) const
{
    bool isOk = fileSys()->isDirExist(getConfPath()) && fileSys()->mkDirsIfNeeded(path, S_IRWXU);
    if (!isOk) {
        MLOGW(common::FunctionID::vc_daemon, LogID::UnableMakeDirs, fileSys()->errCode());
    }

    return isOk;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
