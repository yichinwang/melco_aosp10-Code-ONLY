/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PartitionManager.h"
#include "KeyInstallCommonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {


namespace {
static const std::string storageMountPath = "/storage/";
}

// /mnt/vendori/oemkeys partition files:
static const std::string KEYSBLOBS = "/mnt/vendor/oemkeys/blobs/";
static const std::string KEYSBLOBSFNAME = "/blob";
static const std::string KEYINSTALLSTATUS = "/mnt/vendor/oemkeys/status/keyinstall";
//flash drive files:
static const std::string RAWKEYS = "/rawkeys/";
static const std::string RAWKEYSFNAME = "/rawkey.p8";


std::string PartitionManager::getRawKeysFolder() const
{
    auto mountedStorages = m_fio->getSubFolders(storageMountPath);
    std::string retVal;
    for (const auto &storageFolder : mountedStorages)
    {
        auto rawKeysFolder = storageFolder;
        rawKeysFolder.append(RAWKEYS);
        if (m_fio->access(rawKeysFolder, R_OK) == IOErrorCodes::OK)
        {
            LOGD(GuardWrapperCommon::getGuard().getLogger(),
                "Found rawkeys folder in %s", storageFolder.c_str());
            retVal = storageFolder;
            break;
        }
    }
    return retVal;
}

OperationStatus PartitionManager::readBlob(const std::string& keyName,
                                           std::vector<uint8_t> &outBlob)
{
    auto res = OperationStatus::OK;

    std::string blob_file(KEYSBLOBS);
    blob_file.append(keyName).append(KEYSBLOBSFNAME);

    LOGD(GuardWrapperCommon::getGuard().getLogger(),
        "Reading blob file: %s", blob_file.c_str());

    if (m_fio->getFileContent(blob_file, outBlob) != IOErrorCodes::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to read file: %s", blob_file.c_str());
        res = OperationStatus::BLOB_READ_ERROR;
    }
    return res;
}

OperationStatus PartitionManager::readRawKey(const std::string& keyName,
                                             std::vector<uint8_t> &outRawKey)
{
    auto res = OperationStatus::OK;
    auto rawKeysPath = getRawKeysFolder();
    if (rawKeysPath.empty())
    {
        res = OperationStatus::EXTERNAL_STORAGE_MISSING;
    }
    else
    {
        rawKeysPath.append(RAWKEYS).append(keyName).append(RAWKEYSFNAME);
        LOGD(GuardWrapperCommon::getGuard().getLogger(),
            "Reading raw key file: %s", rawKeysPath.c_str());
        if (m_fio->getFileContent(rawKeysPath, outRawKey) != IOErrorCodes::OK)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "Failed to read file: %s", rawKeysPath.c_str());
            res = OperationStatus::RAWKEY_READ_ERROR;
        }
    }

    return res;
}

CANStatus PartitionManager::readInstalledKeysStatus()
{
    CANStatus status;
    std::vector<uint8_t> can_status;
    std::string installedkeysstatus(KEYINSTALLSTATUS);
    memset(&status, 0, sizeof(CANStatus));
    status.errcode = OperationStatus::KEY_INST_STATUS_READ_ERROR;
    LOGD(GuardWrapperCommon::getGuard().getLogger(),
        "Reading key install status from file: %s", installedkeysstatus.c_str());

    if (m_fio->getFileContent(installedkeysstatus, can_status) != IOErrorCodes::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to read file: %s", installedkeysstatus.c_str());
    }
    else
    {
        if (can_status.size() == sizeof(CANStatus))
        {
            memcpy(&status, can_status.data(), sizeof(CANStatus));
        }
        else
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "Size of read blob(%d) != size of CANStatus(%d)",
                    (int)can_status.size(), (int)sizeof(CANStatus));
        }
    }
    return status;
}

OperationStatus PartitionManager::saveBlob(const std::string& keyName,
                                           const std::vector<uint8_t> &wrapkey)
{
    auto res = OperationStatus::OK;
    std::string blob_file(KEYSBLOBS);
    blob_file.append(keyName).append(KEYSBLOBSFNAME);

    LOGD(GuardWrapperCommon::getGuard().getLogger(),
        "Writing blob file: %s", blob_file.c_str());

    IOErrorCodes put_code = m_fio->putFileContent(blob_file, wrapkey);
    if (put_code != IOErrorCodes::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to write file: %s", blob_file.c_str());
        res = OperationStatus::BLOB_WRITE_ERROR;
    }
    return res;
}

OperationStatus PartitionManager::saveInstalledKeysStatus(OperationStatus status)
{
    auto res = OperationStatus::OK;
    std::vector<uint8_t> can_status = {static_cast<uint8_t>(status), 0, 0, 0, 0, 0, 0, 0};

    std::string installedkeysstatus(KEYINSTALLSTATUS);
    LOGD(GuardWrapperCommon::getGuard().getLogger(),
        "Saving key install status to file: %s", installedkeysstatus.c_str());
    if (m_fio->putFileContent(installedkeysstatus, can_status, false) != IOErrorCodes::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to write file: %s", installedkeysstatus.c_str());
        res = OperationStatus::KEY_INST_STATUS_WRITE_ERROR;
    }

    return res;
}

OperationStatus PartitionManager::removeBlob(const std::string &keyName)
{
    auto res = OperationStatus::OK;
    std::string blob_file(KEYSBLOBS);
    blob_file.append(keyName).append(KEYSBLOBSFNAME);

    LOGD(GuardWrapperCommon::getGuard().getLogger(),
        "Removing blob file: %s", blob_file.c_str());
    IOErrorCodes retCode = m_fio->removeFile(blob_file);
    if (retCode != IOErrorCodes::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to remove file: %s", blob_file.c_str());
        res = OperationStatus::BLOB_REMOVE_ERROR;
    }
    return res;
}


} // libkeyinstallcommon
} // ahu
} // mitsubishielectric
} // com
