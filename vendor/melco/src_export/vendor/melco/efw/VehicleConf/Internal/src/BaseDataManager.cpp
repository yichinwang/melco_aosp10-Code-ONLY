/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BaseDataManager.h"
#include "Error.h"
#include "Log.h"
#include "libVehicleConfigInternal.h"
#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using common::ERR_FAILED;
using common::ERR_SUCCESS;
using common::MLOGW;

// Abnormal size check for JAVA_APPS_START_CONFIG
const int kFileCheckSize = 3;

BaseDataManager::BaseDataManager(std::shared_ptr<IFileSys> fileSys,
                                 const std::string& confPath,
                                 const std::string& defConfPath)
    : mFileSys(fileSys)
    , mConfPath(confPath)
    , mDefConfPath(defConfPath)
{
}

bool impl::BaseDataManager::getPathForRead(const std::string& key,
                                           KeyType type,
                                           std::string& path) const
{
    bool isOk = false;
    std::string absPath, defAbsPath, tmpKey;
    if (isValidKey(key)) {
        tmpKey = key;
        std::replace(tmpKey.begin(), tmpKey.end(), '.', '/');

        absPath = mConfPath + tmpKey + getExtByType(type);
        defAbsPath = mDefConfPath + tmpKey + getExtByType(type);

        if (mFileSys->isFileExist(absPath)) {
            // WA to ensure that LATE_APP_SERVICES_START_CONFIG is not corrupted
            if (absPath.find("LATE_APP_SERVICES_START_CONFIG") == std::string::npos) {
                path = absPath;
                isOk = true;
            }
            else {
                std::vector<uint8_t> tmp(kFileCheckSize);

                if (mFileSys->read(absPath, tmp, kFileCheckSize, 0)) {
                    if (tmp[kFileCheckSize - 1] != 0) {
                        path = absPath;
                        isOk = true;
                    }
                }

                if (!isOk) {
                    MLOGW(common::FunctionID::vc_daemon, LogID::BrokenData, key.c_str());
                }
            }
        }

        if (!isOk) {
            if (mFileSys->isFileExist(defAbsPath)) {
                path = defAbsPath;
                isOk = true;
            }
            else {
                MLOGW(common::FunctionID::vc_daemon, LogID::KeyNotExist, fileSys()->errCode(),
                      key.c_str());
            }
        }
    }

    else {
        MLOGW(common::FunctionID::vc_daemon, LogID::InvalidKey, key.c_str());
    }

    return isOk;
}

bool impl::BaseDataManager::getPathForWrite(const std::string& key,
                                            KeyType type,
                                            std::string& path) const
{
    bool isOk = false;
    if (isValidKey(key)) {
        path = key;
        std::replace(path.begin(), path.end(), '.', '/');
        path = mConfPath + path + getExtByType(type);
        isOk = true;
    }
    else {
        MLOGW(common::FunctionID::vc_daemon, LogID::InvalidKey, key.c_str());
    }

    return isOk;
}

bool BaseDataManager::isValidKey(const std::string& key) const
{
    // if key isnt empty and begins or ends with '.'
    bool allowed = !key.empty() && key.front() != '.' && key.back() != '.';
    // Check for prohibited symbols: all exept A-z1-9._
    if (allowed) {
        for (const char& ch : key) {
            if (!(std::isalpha(ch) || std::isdigit(ch) || ch == '.' || ch == '_')) {
                allowed = false;
                break;
            }
        }
    }
    return allowed;
}

std::string BaseDataManager::getExtByType(KeyType type) const
{
    std::string ext;
    switch (type) {
    case KeyType::Int:
        ext = INT_EXT;
        break;
    case KeyType::Byte:
        ext = BYTE_EXT;
        break;
    case KeyType::String:
        ext = STRING_EXT;
        break;
    case KeyType::ByteArray:
        ext = BYTE_ARRAY_EXT;
        break;
    default:
        break;
    }
    return ext;
}

KeyType BaseDataManager::getTypeByExt(const std::string& ext) const
{
    KeyType type = KeyType::Undefined;
    if (ext == BYTE_EXT) {
        type = KeyType::Byte;
    }
    else if (ext == INT_EXT) {
        type = KeyType::Int;
    }
    else if (ext == STRING_EXT) {
        type = KeyType::String;
    }
    else if (ext == BYTE_ARRAY_EXT) {
        type = KeyType::ByteArray;
    }
    return type;
}

const std::shared_ptr<IFileSys>& BaseDataManager::fileSys() const { return mFileSys; }

const std::string& BaseDataManager::getConfPath() const { return mConfPath; }

const std::string& BaseDataManager::getDefConfPath() const { return mDefConfPath; }

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
