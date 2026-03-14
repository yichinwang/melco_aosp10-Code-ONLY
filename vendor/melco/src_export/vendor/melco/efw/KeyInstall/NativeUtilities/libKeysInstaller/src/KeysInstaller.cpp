/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeysInstaller.h"
#include "KeysInstallerLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeysinstaller {

using libkeyinstallcommon::IS_State;
using libkeyinstallcommon::KeyInfo;
using libkeyinstallcommon::ValidationStatus;
using libkeyinstalldaemoncommunication::OperationStatus;

namespace {
template<typename... Args>
bool doCallSequence(Args... args)
{
    return (... && args());
}
}

void KeysInstallerDevelopment::startSequence() const
{
    switch (mInstallSequence->getState())
    {
    case IS_State::INSTALLED:
    {
        LOGD(GuardWrapperInst::getGuard().getLogger(),
            "OemKeyManagerImpl: Keys are installed");
        bool res = verifyKeys();
        if (res)
        {
            LOGD(GuardWrapperInst::getGuard().getLogger(),
                "OemKeyManagerImpl: Caching keys");
            res = cacheKeys();
            if (!res)
            {
                LOGERR(GuardWrapperInst::getGuard().getLogger(),
                    "OemKeyManagerImpl: Caching keys failed");
            }
        }
        else
        {
            LOGD(GuardWrapperInst::getGuard().getLogger(),
                "OemKeyManagerImpl: Upgrading keys");
            res = upgradeAndCacheKeys();
            if (!res)
            {
                LOGERR(GuardWrapperInst::getGuard().getLogger(),
                    "OemKeyManagerImpl: Upgrading keys failed");
            }
        }
        break;
    }
    case IS_State::NOT_INSTALLED: [[fallthrough]];
    case IS_State::ERROR:
    {
        auto res = cacheDefaultKeys();
        if (!res)
        {
            LOGERR(GuardWrapperInst::getGuard().getLogger(),
                "OemKeyManagerImpl: Caching default keys failed");
        }
        break;
    }
    default:
        LOGW(GuardWrapperInst::getGuard().getLogger(),
            "OemKeyManagerImpl: Keys not installed");
        break;
    }

    if (mInstallSequence->getState() == IS_State::VERIFICATION_REQUIRED)
    {
        LOGD(GuardWrapperInst::getGuard().getLogger(),
            "Starting keys verification");
        auto result = mKeysKeeper->forEachClient([this](const KeyInfo &clientKeyInfo) -> bool {
            auto retVal = validateKey(clientKeyInfo.keyName, {});
            LOGD(GuardWrapperInst::getGuard().getLogger(),
                "Key %s validation result: %d", clientKeyInfo.keyName, static_cast<int>(retVal));
            return retVal;
        });
        LOGD(GuardWrapperInst::getGuard().getLogger(),
            "All keys validation result: %d", static_cast<int>(result));
    }

    mExternalStorageManagerThread = std::thread([this](){
        LOGD(GuardWrapperInst::getGuard().getLogger(),
            "External Storage Manager Thread: Starting");
        mExternalStorageManager->start([this](std::string mountPath [[maybe_unused]]) {
            auto retVal = installKeys();
            LOGD(GuardWrapperInst::getGuard().getLogger(),
                "Keys installation: %d", static_cast<int>(retVal));
        });
    });
}

void KeysInstallerDevelopment::stopSequence() const
{
    LOGD(GuardWrapperInst::getGuard().getLogger(),
        "External Storage Manager Thread: Stopping");
    mExternalStorageManager->stop();
    mExternalStorageManagerThread.join();
}

bool KeysInstallerDevelopment::validateKey(const std::string &keyName, const std::vector<uint8_t>
                                   &validationData) const
{
    ValidationStatus validationStatus = ValidationStatus::GENERAL_ERROR;

    auto status = mInstallSequence->getState();
    if (status == IS_State::VERIFICATION_REQUIRED)
    {
        validationStatus = mKeysKeeper->validateKeyBlob(
                    keyName, [&](const KeyInfo &clientKeyInfo) -> ValidationStatus {
            std::vector<uint8_t> blob;
            OperationStatus err = mPartitionMan->readBlob(keyName, blob);
            ValidationStatus retVal = ValidationStatus::PROVIDED_KEY_NOT_FOUND;
            if (err != OperationStatus::OK)
            {
                LOGW(GuardWrapperInst::getGuard().getLogger(),
                    "Could not read key blob for validation");
            }
            else
            {
                LOGD(GuardWrapperInst::getGuard().getLogger(),
                    "Validation data size: %d", static_cast<int>(validationData.size()));
                LOGD(GuardWrapperInst::getGuard().getLogger(),
                    "Blob data size: %d", static_cast<int>(blob.size()));
                LOGD(GuardWrapperInst::getGuard().getLogger(),
                    "Key type: %d", static_cast<int>(clientKeyInfo.type));
                auto retVerify = mBlobMan->verifyKey(blob, clientKeyInfo, validationData);
                retVal = retVerify ? (ValidationStatus::PROVIDED_KEY_VALID)
                                   : (ValidationStatus::PROVIDED_KEY_INVALID);
            }
            return retVal;
        });

        if (validationStatus == ValidationStatus::ALL_KEYS_VALID)
        {
            auto res = cacheKeys();
            if (!res)
            {
                LOGERR(GuardWrapperInst::getGuard().getLogger(),
                    "OemKeyManagerImpl: Caching keys failed");
            }
            mInstallSequence->changeState(IS_State::INSTALLED);
            mPartitionMan->saveInstalledKeysStatus(OperationStatus::OK);
        }

        if (validationStatus == ValidationStatus::PROVIDED_KEY_INVALID)
        {
            auto res = cacheDefaultKeys();
            if (!res)
            {
                LOGERR(GuardWrapperInst::getGuard().getLogger(),
                    "OemKeyManagerImpl: Caching default keys failed");
            }
            mInstallSequence->changeState(IS_State::ERROR);
            auto removalResult = mKeysKeeper->forEachClient([this](const KeyInfo &clientKeyInfo)
                                                            -> bool {
                OperationStatus err = mPartitionMan->removeBlob(clientKeyInfo.keyName);
                if (err != OperationStatus::OK)
                {
                    LOGW(GuardWrapperInst::getGuard().getLogger(),
                        "Could not remove key blob (%s): %d", clientKeyInfo.keyName, static_cast<int>(err));
                }
                return true;
            });
            LOGW(GuardWrapperInst::getGuard().getLogger(),
                "Key blobs removal result: %d", static_cast<int>(removalResult));
        }
    }

    return (validationStatus == ValidationStatus::ALL_KEYS_VALID) ||
            (validationStatus == ValidationStatus::PROVIDED_KEY_VALID);
}

bool KeysInstallerDevelopment::installKeys() const
{
    auto status = mInstallSequence->getState();
    bool retVal = false;
    if ((status == IS_State::NOT_INSTALLED) || (status == IS_State::ERROR))
    {
        retVal = mKeysKeeper->forEachClient([mPartitionMan = mPartitionMan,
                                                mBlobMan = mBlobMan](const KeyInfo &clientKeyInfo) -> bool {
            std::vector<uint8_t> rawKey;
            std::vector<uint8_t> blob;
            const bool res = doCallSequence(
                        [&]() -> bool {
                            const OperationStatus ret = mPartitionMan->readRawKey(clientKeyInfo.keyName, rawKey);
                            const bool retVal = (ret == OperationStatus::OK);
                            if (retVal)
                            {
                                LOGD(GuardWrapperInst::getGuard().getLogger(),
                                    "Install Keys: readRawKey (%s) Success", clientKeyInfo.keyName);
                            }
                            else
                            {
                                LOGW(GuardWrapperInst::getGuard().getLogger(),
                                    "Install Keys: readRawKey (%s) FAIL", clientKeyInfo.keyName);
                            }
                            return retVal;
                        },
                        [&]() -> bool {
                            const OperationStatus ret = mBlobMan->importKey(rawKey, clientKeyInfo, blob, clientKeyInfo.verificationData);
                            const bool retVal = (ret == OperationStatus::OK);
                            if (retVal)
                            {
                                LOGD(GuardWrapperInst::getGuard().getLogger(),
                                    "Install Keys: importKey (%s) Success", clientKeyInfo.keyName);
                            }
                            else
                            {
                                mBlobMan->deleteKey(blob);
                                LOGW(GuardWrapperInst::getGuard().getLogger(),
                                    "Install Keys: importKey (%s) FAIL", clientKeyInfo.keyName);
                            }
                            return retVal;
                        },
                        [&]() -> bool {
                            const OperationStatus ret = mPartitionMan->saveBlob(clientKeyInfo.keyName, blob);
                            const bool retVal = (ret == OperationStatus::OK);
                            if (retVal)
                            {
                                LOGD(GuardWrapperInst::getGuard().getLogger(),
                                    "Install Keys: saveBlob (%s) Success", clientKeyInfo.keyName);
                            }
                            else
                            {
                                LOGW(GuardWrapperInst::getGuard().getLogger(),
                                    "Install Keys: saveBlob (%s) FAIL", clientKeyInfo.keyName);
                            }
                            return retVal;
                        }
                        );
            return res;
        });

        if (retVal)
        {
            mInstallSequence->changeState(IS_State::VERIFICATION_REQUIRED);
            mPartitionMan->saveInstalledKeysStatus(OperationStatus::KEYS_VERIFICATION_REQUIRED);
        }
        else
        {
            mInstallSequence->changeState(IS_State::ERROR);
            mPartitionMan->saveInstalledKeysStatus(OperationStatus::KEYS_VERIFICATION_FAILED);
            removeKeys();
            retVal = false;
        }
    }
    else
    {
        LOGW(GuardWrapperInst::getGuard().getLogger(),
            "Install Keys: unexpected state %d", static_cast<int>(status));
    }
    return retVal;
}

void KeysInstallerDevelopment::removeKeys() const
{
    mKeysKeeper->forEachClient([this](const KeyInfo &clientKeyInfo) -> bool {
        std::vector<uint8_t> blob;
        if (OperationStatus::OK == mPartitionMan->readBlob(clientKeyInfo.keyName, blob))
        {
            mBlobMan->deleteKey(blob);
        }
        mPartitionMan->removeBlob(clientKeyInfo.keyName);
        return true;
    });
}

bool KeysInstallerDevelopment::verifyKeys() const
{
    return mKeysKeeper->forEachClient([mPartitionMan = mPartitionMan,
                                        mBlobMan = mBlobMan](const KeyInfo &clientKeyInfo) -> bool {
        std::vector<uint8_t> blob;
        const OperationStatus err = mPartitionMan->readBlob(clientKeyInfo.keyName, blob);
        bool retVal = false;
        if (err != OperationStatus::OK)
        {
            LOGW(GuardWrapperInst::getGuard().getLogger(),
                "Could not read key blob: %d", static_cast<int>(err));
        }
        else
        {
            const bool res = mBlobMan->verifyKey(blob, clientKeyInfo);
            if (!res)
            {
                LOGW(GuardWrapperInst::getGuard().getLogger(),
                    "Could not verify key blob");
            }
            else
            {
                retVal = true;
            }
        }
        return retVal;
    });
}

bool KeysInstallerDevelopment::cacheKeys() const
{
    return mKeysKeeper->forEachClientWithCache([mPartitionMan = mPartitionMan](const std::string &keyName) ->
                                               std::optional<std::vector<uint8_t>> {
        std::vector<uint8_t> blob;
        const OperationStatus err = mPartitionMan->readBlob(keyName, blob);
        std::optional<std::vector<uint8_t>> retVal = std::nullopt;
        if (err != OperationStatus::OK)
        {
            LOGW(GuardWrapperInst::getGuard().getLogger(),
                "Could not read key blob for caching");
        }
        else
        {
            retVal = blob;
        }
        return retVal;
    });
}

bool KeysInstallerDevelopment::cacheDefaultKeys() const
{
    return mKeysKeeper->forEachClientWithDefaultCache(
                [mBlobMan = mBlobMan](const KeyInfo &clientKeyInfo, std::vector<uint8_t> &key) ->
                std::optional<std::vector<uint8_t>>
    {
        std::vector<uint8_t> blob;
        const OperationStatus err = mBlobMan->importKey(key, clientKeyInfo, blob, {});
        std::optional<std::vector<uint8_t>> retVal = std::nullopt;
        if (err != OperationStatus::OK)
        {
            LOGW(GuardWrapperInst::getGuard().getLogger(),
                "Could not import default key blob for caching");
        }
        else
        {
            retVal = blob;
        }
        return retVal;
    });
}

bool KeysInstallerDevelopment::upgradeAndCacheKeys() const
{
    return mKeysKeeper->forEachClientWithCache([mPartitionMan = mPartitionMan,
                                                mBlobMan = mBlobMan](const std::string &keyName) ->
                                               std::optional<std::vector<uint8_t>> {
        std::vector<uint8_t> blob;
        const OperationStatus err = mPartitionMan->readBlob(keyName, blob);
        std::optional<std::vector<uint8_t>> retVal = std::nullopt;
        if (err != OperationStatus::OK)
        {
            LOGW(GuardWrapperInst::getGuard().getLogger(),
                "Could not read key blob for upgrade");
        }
        else
        {
            std::vector<uint8_t> upgradedBlob;
            const bool res = mBlobMan->upgradeKey(blob, upgradedBlob);
            if (!res)
            {
                LOGW(GuardWrapperInst::getGuard().getLogger(),
                    "Could not upgrade key");
            }
            else
            {
                retVal = upgradedBlob;
                const OperationStatus ret = mPartitionMan->saveBlob(keyName, upgradedBlob);
                if (ret != OperationStatus::OK)
                {
                    LOGW(GuardWrapperInst::getGuard().getLogger(),
                        "Upgrade Key: saveBlob (%s) FAIL", keyName.c_str());
                }
                else
                {
                    LOGD(GuardWrapperInst::getGuard().getLogger(),
                        "Upgrade Key: saveBlob (%s) Success", keyName.c_str());
                }
            }
        }
        return retVal;
    });
}

} // namespace libkeysinstaller
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
