/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BlobManager.h"

#include <android/hardware/keymaster/4.0/IKeymasterDevice.h>
#include <iomanip>
#include <sstream>
#include <string.h>

#include "BlobManagerValidationData.h"
#include "KeyInstallCommonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {

using ::android::hardware::hidl_string;
using ::android::hardware::hidl_vec;
using namespace ::android::hardware::keymaster::V4_0;
using libkeyinstalllogwrapper::Logger;

namespace {
android::sp<IKeymasterDevice> androidKeymaster = IKeymasterDevice::getService();

static constexpr uint64_t PUBLIC_EXPONENT   = 65537;
static constexpr uint64_t KEY_SIZE_RSA      = 2048;
static constexpr uint32_t CHUNK_SZ          = 47;

hidl_vec<uint8_t> EncryptAes(const hidl_vec<uint8_t>&, hidl_vec<uint8_t>&,
                             const hidl_vec<uint8_t>&);
hidl_vec<uint8_t> DecryptAes(const hidl_vec<uint8_t>&, const hidl_vec<uint8_t>&,
                             const hidl_vec<uint8_t>&);
hidl_vec<uint8_t> EncryptRsa(const hidl_vec<uint8_t>&, const hidl_vec<uint8_t>&);
hidl_vec<uint8_t> DecryptRsa(const hidl_vec<uint8_t>&, const hidl_vec<uint8_t>&);

std::ostringstream bin2hex(const std::vector<uint8_t>& hex, bool upper_case = true,
                           uint32_t delimiter = 16)
{
    std::ostringstream ret;

    for (std::size_t i = 0; i < hex.size();)
    {
        uint32_t z = hex[i++] & 0xFF;
        ret << std::hex
            << std::setfill('0')
            << std::setw(2)
            << (upper_case ? std::uppercase : std::nouppercase)
            << z;

        if (i % delimiter == 0)
        {
            continue;
        }

        ret << " ";
    }

    return ret;
}

void dumpBlob(const std::vector<uint8_t>& keyBlob)
{
    std::string kb{bin2hex(keyBlob).str()};

    auto size = kb.size();

    LOGD(GuardWrapperCommon::getGuard().getLogger(),
        "Printing blob, size: %d", keyBlob.size());

    if (size <= CHUNK_SZ)
    {
        LOGD(GuardWrapperCommon::getGuard().getLogger(),
            "Blob | %s", kb.c_str());
    }
    else
    {
        auto ps = size / CHUNK_SZ;
        auto residual = size - (CHUNK_SZ * ps);
        for (size_t i = 0; i < ps; ++i)
        {
            std::string b (kb.begin() + (i * CHUNK_SZ), kb.begin() + (i * CHUNK_SZ) + CHUNK_SZ);
            LOGD(GuardWrapperCommon::getGuard().getLogger(),
                "Blob | %s", b.c_str());
        }

        if (residual)
        {
            std::string b (kb.begin() + (ps * CHUNK_SZ), kb.begin() + (ps * CHUNK_SZ) + residual);
            LOGD(GuardWrapperCommon::getGuard().getLogger(),
                "Blob | %s", b.c_str());
        }
    }
}

bool compareAndLog(const hidl_vec<uint8_t> &expected, const hidl_vec<uint8_t> &actual)
{
    bool retVal = false;
    if ((actual.size() > 0) && std::equal(expected.begin(), expected.end(), actual.begin()))
    {
        LOGD(GuardWrapperCommon::getGuard().getLogger(),
            "Sanity check for key blob: PASS (sizes %d vs %d)",
                        static_cast<int>(expected.size()),
                        static_cast<int>(actual.size()));
        retVal = true;
    }
    else
    {
        LOGD(GuardWrapperCommon::getGuard().getLogger(),
            "Sanity check for key blob: FAIL (sizes %d vs %d)",
                        static_cast<int>(expected.size()),
                        static_cast<int>(actual.size()));
        dumpBlob(expected);
        dumpBlob(actual);
    }
    return retVal;
}

bool doSanityCheck(const std::vector<uint8_t>& keyBlob, const KM_KeyType type,
                   const std::vector<uint8_t> &verificationData = {})
{
    bool retVal = false;
    if (androidKeymaster == nullptr)
    {
        LOGERR(GuardWrapperCommon::getGuard().getLogger(),
            "FAILURE (No keymaster device found)");
    }
    else
    {
        switch (type)
        {
        case KM_KeyType::AES:
        {
            if (verificationData.size() == 0)
            {
                hidl_vec<uint8_t> initVec;
                hidl_vec<uint8_t> localVerificationDataEncrypted;
                localVerificationDataEncrypted = EncryptAes(keyBlob, initVec, sanityCheckData);
                if (localVerificationDataEncrypted.size() == 0)
                {
                    LOGW(GuardWrapperCommon::getGuard().getLogger(),
                        "Could not encrypt with AES");
                }
                else
                {
                    hidl_vec<uint8_t> verificationDataDecrypted = DecryptAes(
                                keyBlob, initVec, localVerificationDataEncrypted);
                    retVal = compareAndLog(sanityCheckData, verificationDataDecrypted);
                }
            }
            else
            {
                hidl_vec<uint8_t> verificationDataDecrypted = DecryptAes(keyBlob, sanityCheckNonce,
                                                                         verificationData);
                retVal = compareAndLog(sanityCheckDataExt, verificationDataDecrypted);
            }
            break;
        }
        case KM_KeyType::RSA:
        {
            if (verificationData.size() == 0)
            {
                hidl_vec<uint8_t> localVerificationDataEncrypted;
                localVerificationDataEncrypted = EncryptRsa(keyBlob, sanityCheckData);
                if (localVerificationDataEncrypted.size() == 0)
                {
                    LOGW(GuardWrapperCommon::getGuard().getLogger(),
                        "Could not encrypt with AES");
                }
                else
                {
                    hidl_vec<uint8_t> verificationDataDecrypted = DecryptRsa(
                                keyBlob, localVerificationDataEncrypted);
                    retVal = compareAndLog(sanityCheckData, verificationDataDecrypted);
                }
            }
            else
            {
                hidl_vec<uint8_t> verificationDataDecrypted = DecryptRsa(keyBlob, verificationData);
                retVal = compareAndLog(sanityCheckDataExt, verificationDataDecrypted);
            }
            break;
        }
        default:
            LOGW(GuardWrapperCommon::getGuard().getLogger(), "Invalid KeyType");
            break;
        }
    }

    return retVal;
}

hidl_vec<uint8_t> EncryptRsa(const hidl_vec<uint8_t>& keyBlob,
                             const hidl_vec<uint8_t>& dataToEncrypt)
{
    ErrorCode error = ErrorCode::OK;

    hidl_vec<KeyParameter> beginOutParams;
    OperationHandle currentHandle = 0;
    auto kmBeginCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _beginOutParams,
            OperationHandle _currentHandle)
    {
        error = _error;
        beginOutParams = _beginOutParams;
        currentHandle = _currentHandle;
    };

    KeyParameter paramPadding = {Tag::PADDING, {}, {}};
    paramPadding.f.paddingMode = PaddingMode::RSA_PKCS1_1_5_ENCRYPT;

    hidl_vec<KeyParameter> beginParams = {paramPadding};
    auto res = androidKeymaster->begin(KeyPurpose::ENCRYPT, keyBlob, beginParams,
                                       HardwareAuthToken(), kmBeginCb);
    if (res.isOk() && error == ErrorCode::OK)
    {
        uint32_t updateInputConsumed;
        hidl_vec<KeyParameter> updateOutParams;
        hidl_vec<uint8_t> updateOutput;
        auto kmUpdateCb = [&] (ErrorCode _error, uint32_t _updateInputConsumed,
                hidl_vec<KeyParameter> _updateOutParams, hidl_vec<uint8_t> _updateOutput)
        {
            error = _error;
            updateInputConsumed = _updateInputConsumed;
            updateOutParams = _updateOutParams;
            updateOutput = _updateOutput;
        };
        res = androidKeymaster->update(currentHandle, hidl_vec<KeyParameter>(),
                                       dataToEncrypt, HardwareAuthToken(),
                                       VerificationToken(), kmUpdateCb);
    }
    hidl_vec<uint8_t> finishOutput;
    if (res.isOk() && error == ErrorCode::OK)
    {
        hidl_vec<KeyParameter> finishOutParams;
        auto kmFinishCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _finishOutParams,
                hidl_vec<uint8_t> _finishOutput)
        {
            error = _error;
            finishOutParams = _finishOutParams;
            finishOutput = _finishOutput;
        };
        res = androidKeymaster->finish(currentHandle, hidl_vec<KeyParameter>(),
                                       hidl_vec<uint8_t>(), hidl_vec<uint8_t>(),
                                       HardwareAuthToken(), VerificationToken(),
                                       kmFinishCb);
    }
    LOGD(GuardWrapperCommon::getGuard().getLogger(),
         "Encrypt RSA Status: %d", static_cast<int>(error));
    return finishOutput;
}

hidl_vec<uint8_t> DecryptRsa(const hidl_vec<uint8_t>& keyBlob,
                             const hidl_vec<uint8_t>& dataToDecrypt)
{
    ErrorCode error = ErrorCode::OK;

    hidl_vec<KeyParameter> beginOutParams;
    OperationHandle currentHandle = 0;
    auto kmBeginCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _beginOutParams,
            OperationHandle _currentHandle)
    {
        error = _error;
        beginOutParams = _beginOutParams;
        currentHandle = _currentHandle;
    };

    KeyParameter paramPadding = {Tag::PADDING, {}, {}};
    paramPadding.f.paddingMode = PaddingMode::RSA_PKCS1_1_5_ENCRYPT;

    hidl_vec<KeyParameter> beginParams = {paramPadding};
    auto res = androidKeymaster->begin(KeyPurpose::DECRYPT, keyBlob, beginParams,
                                       HardwareAuthToken(), kmBeginCb);
    if (res.isOk() && error == ErrorCode::OK)
    {
        uint32_t updateInputConsumed;
        hidl_vec<KeyParameter> updateOutParams;
        hidl_vec<uint8_t> updateOutput;
        auto kmUpdateCb = [&] (ErrorCode _error, uint32_t _updateInputConsumed,
                hidl_vec<KeyParameter> _updateOutParams, hidl_vec<uint8_t> _updateOutput)
        {
            error = _error;
            updateInputConsumed = _updateInputConsumed;
            updateOutParams = _updateOutParams;
            updateOutput = _updateOutput;
        };
        res = androidKeymaster->update(currentHandle, hidl_vec<KeyParameter>(),
                                       dataToDecrypt, HardwareAuthToken(),
                                       VerificationToken(), kmUpdateCb);
    }
    hidl_vec<uint8_t> finishOutput;
    if (res.isOk() && error == ErrorCode::OK)
    {
        hidl_vec<KeyParameter> finishOutParams;
        auto kmFinishCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _finishOutParams,
                hidl_vec<uint8_t> _finishOutput)
        {
            error = _error;
            finishOutParams = _finishOutParams;
            finishOutput = _finishOutput;
        };
        res = androidKeymaster->finish(currentHandle, hidl_vec<KeyParameter>(),
                                       hidl_vec<uint8_t>(), hidl_vec<uint8_t>(),
                                       HardwareAuthToken(), VerificationToken(),
                                       kmFinishCb);
    }
    LOGD(GuardWrapperCommon::getGuard().getLogger(),
         "Decrypt RSA Status: %d", static_cast<int>(error));
    return finishOutput;
}

bool ImportKeyRsa(const hidl_vec<uint8_t>& keyData, std::vector<uint8_t>& blob, const std::vector<uint8_t> &verificationData)
{
    ErrorCode error = ErrorCode::OK;

    hidl_vec<uint8_t> keyBlob;
    KeyCharacteristics keyCharacteristics;
    auto kmImportKeyCb = [&] (ErrorCode _error, hidl_vec<uint8_t> _keyBlob,
            KeyCharacteristics _keyCharacteristics)
    {
        error = _error;
        keyBlob = _keyBlob;
        keyCharacteristics = _keyCharacteristics;
    };

    KeyParameter paramAlgorithm = {Tag::ALGORITHM, {Algorithm::RSA}, {}};

    KeyParameter paramPurposeEncrypt = {Tag::PURPOSE, {}, {}};
    paramPurposeEncrypt.f.purpose    = KeyPurpose::ENCRYPT;
    KeyParameter paramPurposeDecrypt = {Tag::PURPOSE, {}, {}};
    paramPurposeDecrypt.f.purpose    = KeyPurpose::DECRYPT;
    KeyParameter paramPurposeSign    = {Tag::PURPOSE, {}, {}};
    paramPurposeSign.f.purpose       = KeyPurpose::SIGN;
    KeyParameter paramPurposeVerify  = {Tag::PURPOSE, {}, {}};
    paramPurposeVerify.f.purpose     = KeyPurpose::VERIFY;
    KeyParameter paramDigest2        = {Tag::DIGEST, {}, {}};
    paramDigest2.f.digest            = Digest::SHA_2_256;
    KeyParameter paramDigest3        = {Tag::DIGEST, {}, {}};
    paramDigest3.f.digest            = Digest::SHA_2_384;
    KeyParameter paramDigest5        = {Tag::DIGEST, {}, {}};
    paramDigest5.f.digest            = Digest::SHA_2_512;

    KeyParameter paramAuth = {Tag::NO_AUTH_REQUIRED, {}, {}};
    paramAuth.f.boolValue = true;

    KeyParameter paramRSAPublicExponent = {Tag::RSA_PUBLIC_EXPONENT, {}, {}};
    paramRSAPublicExponent.f.longInteger = PUBLIC_EXPONENT;

    KeyParameter paramPadding      = {Tag::PADDING, {}, {}};
    paramPadding.f.paddingMode     = PaddingMode::RSA_PKCS1_1_5_ENCRYPT;
    KeyParameter paramSignPadding  = {Tag::PADDING, {}, {}};
    paramSignPadding.f.paddingMode = PaddingMode::RSA_PKCS1_1_5_SIGN;

    hidl_vec<KeyParameter> params = {paramAlgorithm, paramRSAPublicExponent, paramPurposeEncrypt,
                                     paramPurposeDecrypt, paramPurposeSign, paramPurposeVerify,
                                     paramAuth, paramPadding, paramSignPadding, paramDigest2,
                                     paramDigest3, paramDigest5};

    bool isok = androidKeymaster->importKey(params, KeyFormat::PKCS8, keyData,
                                            kmImportKeyCb).isOk();

    auto retVal = false;
    if (isok == false)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(), "Keymaster call failed");
    }
    else
    {
        if (error != ErrorCode::OK)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "Import RSA key blob %d", static_cast<int>(error));
        }
        else
        {
            if (!doSanityCheck(keyBlob, KM_KeyType::RSA, verificationData))
            {
                LOGW(GuardWrapperCommon::getGuard().getLogger(),
                    "Sanity check for RSA key blob: FAILURE, key blob is invalid");
            }
            else
            {
                blob.clear();
                blob.insert(blob.begin(), keyBlob.data(), keyBlob.data() + keyBlob.size());
                retVal = true;
            }
        }
    }
    return retVal;
}

hidl_vec<uint8_t> EncryptAes(const hidl_vec<uint8_t>& keyBlob, hidl_vec<uint8_t>& initVec,
                             const hidl_vec<uint8_t>& dataToEncrypt)
{
    ErrorCode error = ErrorCode::OK;

    hidl_vec<KeyParameter> beginOutParams;
    OperationHandle currentHandle = 0;
    auto kmBeginCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _beginOutParams,
            OperationHandle _currentHandle)
    {
        error = _error;
        beginOutParams = _beginOutParams;
        currentHandle = _currentHandle;
    };

    KeyParameter paramPadding = {Tag::PADDING, {}, {}};
    paramPadding.f.paddingMode = PaddingMode::PKCS7;

    KeyParameter paramBlockMode = {Tag::BLOCK_MODE, {}, {}};
    paramBlockMode.f.blockMode = BlockMode::CBC;

    std::vector<KeyParameter> beginParamsVect = {paramPadding, paramBlockMode};
    if (initVec.size() != 0)
    {
        KeyParameter paramIV = {Tag::NONCE, {}, {}};
        paramIV.blob = initVec;
        beginParamsVect.push_back(paramIV);
    }
    hidl_vec<KeyParameter> beginParams = {std::begin(beginParamsVect), std::end(beginParamsVect)};

    auto res = androidKeymaster->begin(KeyPurpose::ENCRYPT, keyBlob, beginParams,
                                       HardwareAuthToken(), kmBeginCb);
    if (res.isOk() && error == ErrorCode::OK)
    {
        if (initVec.size() == 0)
        {
            for (unsigned int i = 0; i < beginOutParams.size(); i++)
            {
                if (beginOutParams[i].tag == Tag::NONCE)
                {
                    initVec = beginOutParams[i].blob;
                }
            }
        }
    }
    hidl_vec<uint8_t> updateOutput;
    if (res.isOk() && error == ErrorCode::OK)
    {
        uint32_t updateInputConsumed;
        hidl_vec<KeyParameter> updateOutParams;
        auto kmUpdateCb = [&] (ErrorCode _error, uint32_t _updateInputConsumed,
                hidl_vec<KeyParameter> _updateOutParams, hidl_vec<uint8_t> _updateOutput)
        {
            error = _error;
            updateInputConsumed = _updateInputConsumed;
            updateOutParams = _updateOutParams;
            updateOutput = _updateOutput;
        };

        hidl_vec<KeyParameter> updateParams = {paramPadding};
        res = androidKeymaster->update(currentHandle, updateParams,
                                       dataToEncrypt, HardwareAuthToken(),
                                       VerificationToken(), kmUpdateCb);
    }
    hidl_vec<uint8_t> finalOutput;
    if (res.isOk() && error == ErrorCode::OK)
    {
        hidl_vec<KeyParameter> finishOutParams;
        hidl_vec<uint8_t> finishOutput;
        auto kmFinishCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _finishOutParams,
                hidl_vec<uint8_t> _finishOutput)
        {
            error = _error;
            finishOutParams = _finishOutParams;
            finishOutput = _finishOutput;
        };
        res = androidKeymaster->finish(currentHandle, hidl_vec<KeyParameter>(),
                                       hidl_vec<uint8_t>(), hidl_vec<uint8_t>(),
                                       HardwareAuthToken(), VerificationToken(),
                                       kmFinishCb);
        finalOutput.resize(updateOutput.size() + finishOutput.size());
        memcpy(finalOutput.data()                      , updateOutput.data(), updateOutput.size());
        memcpy(finalOutput.data() + updateOutput.size(), finishOutput.data(), finishOutput.size());
    }
    LOGD(GuardWrapperCommon::getGuard().getLogger(),
         "Encrypt AES Status: %d", static_cast<int>(error));
    return finalOutput;
}

hidl_vec<uint8_t> DecryptAes(const hidl_vec<uint8_t>& keyBlob, const hidl_vec<uint8_t>& initVec,
                             const hidl_vec<uint8_t>& dataToDecrypt)
{
    ErrorCode error = ErrorCode::OK;

    hidl_vec<KeyParameter> beginOutParams;
    OperationHandle currentHandle = 0;
    auto kmBeginCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _beginOutParams,
            OperationHandle _currentHandle)
    {
        error = _error;
        beginOutParams = _beginOutParams;
        currentHandle = _currentHandle;
    };

    KeyParameter paramPadding = {Tag::PADDING, {}, {}};
    paramPadding.f.paddingMode = PaddingMode::PKCS7;

    KeyParameter paramBlockMode = {Tag::BLOCK_MODE, {}, {}};
    paramBlockMode.f.blockMode = BlockMode::CBC;

    KeyParameter paramIV = {Tag::NONCE, {}, {}};
    paramIV.blob = initVec;

    hidl_vec<KeyParameter> beginParams = {paramPadding, paramBlockMode, paramIV};
    auto res = androidKeymaster->begin(KeyPurpose::DECRYPT, keyBlob,
                                       beginParams, HardwareAuthToken(),
                                       kmBeginCb);
    hidl_vec<uint8_t> updateOutput;                                   
    if (res.isOk() && error == ErrorCode::OK)
    {
        uint32_t updateInputConsumed;
        hidl_vec<KeyParameter> updateOutParams;
        auto kmUpdateCb = [&] (ErrorCode _error, uint32_t _updateInputConsumed,
                hidl_vec<KeyParameter> _updateOutParams, hidl_vec<uint8_t> _updateOutput)
        {
            error = _error;
            updateInputConsumed = _updateInputConsumed;
            updateOutParams = _updateOutParams;
            updateOutput = _updateOutput;
        };

        hidl_vec<KeyParameter> updateParams = {paramPadding};
        res = androidKeymaster->update(currentHandle, updateParams,
                                       dataToDecrypt, HardwareAuthToken(),
                                       VerificationToken(), kmUpdateCb);
    }
    hidl_vec<uint8_t> finalOutput;
    if (res.isOk() && error == ErrorCode::OK)
    {
        hidl_vec<KeyParameter> finishOutParams;
        hidl_vec<uint8_t> finishOutput;
        auto kmFinishCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _finishOutParams,
                hidl_vec<uint8_t> _finishOutput)
        {
            error = _error;
            finishOutParams = _finishOutParams;
            finishOutput = _finishOutput;
        };
        res = androidKeymaster->finish(currentHandle, hidl_vec<KeyParameter>(),
                                       hidl_vec<uint8_t>(), hidl_vec<uint8_t>(),
                                       HardwareAuthToken(), VerificationToken(),
                                       kmFinishCb);
        finalOutput.resize(updateOutput.size() + finishOutput.size());
        memcpy(finalOutput.data()                      , updateOutput.data(), updateOutput.size());
        memcpy(finalOutput.data() + updateOutput.size(), finishOutput.data(), finishOutput.size());
    }
    LOGD(GuardWrapperCommon::getGuard().getLogger(),
         "Decrypt AES Status: %d", static_cast<int>(error));
    return finalOutput;
}

bool ImportKeyAes(const hidl_vec<uint8_t>& keyData, uint64_t keySize, std::vector<uint8_t>& blob, const std::vector<uint8_t> &verificationData)
{
    ErrorCode error = ErrorCode::OK;

    hidl_vec<uint8_t> keyBlob;
    KeyCharacteristics keyCharacteristics;
    auto kmImportKeyCb = [&] (ErrorCode _error, hidl_vec<uint8_t> _keyBlob,
            KeyCharacteristics _keyCharacteristics)
    {
        error = _error;
        keyBlob = _keyBlob;
        keyCharacteristics = _keyCharacteristics;
    };

    KeyParameter paramAlgorithm = {Tag::ALGORITHM, {Algorithm::AES}, {}};

    KeyParameter paramKeysize = {Tag::KEY_SIZE, {}, {}};
    paramKeysize.f.longInteger = keySize;

    KeyParameter paramBlockMode = {Tag::BLOCK_MODE, {}, {}};
    paramBlockMode.f.blockMode = BlockMode::CBC;

    KeyParameter paramAuth = {Tag::NO_AUTH_REQUIRED, {}, {}};
    paramAuth.f.boolValue = true;

    KeyParameter paramPadding = {Tag::PADDING, {}, {}};
    paramPadding.f.paddingMode = PaddingMode::PKCS7;

    KeyParameter paramPurposeEncrypt = {Tag::PURPOSE, {}, {}};
    paramPurposeEncrypt.f.purpose = KeyPurpose::ENCRYPT;
    KeyParameter paramPurposeDecrypt = {Tag::PURPOSE, {}, {}};
    paramPurposeDecrypt.f.purpose = KeyPurpose::DECRYPT;

    hidl_vec<KeyParameter> params = {paramAlgorithm, paramKeysize, paramBlockMode, paramAuth,
                                     paramPadding, paramPurposeEncrypt,
                                     paramPurposeDecrypt};

    androidKeymaster->importKey(params, KeyFormat::RAW, keyData, kmImportKeyCb);

    auto retVal = false;
    if (error != ErrorCode::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Import AES key blob %d", static_cast<int>(error));
    }
    else
    {
        if (!doSanityCheck(keyBlob, KM_KeyType::AES, verificationData))
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "Sanity check for AES key blob: FAILURE, key blob is invalid");
        }
        else
        {
            blob.clear();
            blob.insert(blob.begin(), keyBlob.data(), keyBlob.data() + keyBlob.size());
            retVal = true;
        }
    }
    return retVal;
}
}

OperationStatus BlobManager::importKey(const std::vector<uint8_t> &key, const KeyInfo &keyInfo,
                                       std::vector<uint8_t> &blob, const std::vector<uint8_t> &verificationData)
{
    hidl_vec<uint8_t> hidlKey(key);
    bool result = false;
    auto retVal = OperationStatus::IMPORT_KEY_ERROR;

    if (androidKeymaster == nullptr)
    {
        LOGERR(GuardWrapperCommon::getGuard().getLogger(),
            "FAILURE (No keymaster device found)");
    }
    else
    {
        switch (keyInfo.type)
        {
        case KM_KeyType::AES:
        {
            result = ImportKeyAes(hidlKey, keyInfo.keySize, blob, verificationData);
            break;
        }
        case KM_KeyType::RSA:
        {
            result = ImportKeyRsa(hidlKey, blob, verificationData);
            break;
        }
        default:
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "Invalid KeyType in importKey");
            result = false;
            break;
        }
        retVal = result ? OperationStatus::OK : OperationStatus::IMPORT_KEY_ERROR;
    }
    return retVal;
}

bool BlobManager::verifyKey(const std::vector<uint8_t>& keyBlob, const KeyInfo &keyInfo)
{
    return doSanityCheck(keyBlob, keyInfo.type);
}

bool BlobManager::verifyKey(const std::vector<uint8_t>& keyBlob, const KeyInfo &keyInfo,
                            const std::vector<uint8_t> &verificationData)
{
    return doSanityCheck(keyBlob, keyInfo.type, verificationData);
}

bool BlobManager::upgradeKey(const std::vector<uint8_t>& blob, std::vector<uint8_t>& upgradeBlob)
{
    auto retVal = false;
    if (androidKeymaster == nullptr)
    {
        LOGERR(GuardWrapperCommon::getGuard().getLogger(),
            "FAILURE (No keymaster device found)");
    }
    else
    {
        ErrorCode error = ErrorCode::OK;
        hidl_vec<uint8_t> upgradedKeyBlob;
        auto kmUpgradeCb = [&] (ErrorCode _error, hidl_vec<uint8_t> _upgradedKeyBlob)
        {
            error = _error;
            upgradedKeyBlob = _upgradedKeyBlob;
        };
        hidl_vec<KeyParameter> upgradeParams;
        auto res = androidKeymaster->upgradeKey(blob, upgradeParams, kmUpgradeCb);
        if (!res.isOk())
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "FAILURE (Upgrade failed: %s)", res.description().c_str());
        }
        else if (error != ErrorCode::OK)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "FAILURE (Upgrade failed: %d)", (int)error);
        }
        else
        {
            LOGD(GuardWrapperCommon::getGuard().getLogger(),
                "OK (upgraded size: %d)", upgradedKeyBlob.size());
            upgradeBlob.clear();
            upgradeBlob.insert(upgradeBlob.begin(), upgradedKeyBlob.data(), upgradedKeyBlob.data()
                               + upgradedKeyBlob.size());
            retVal = true;
        }
    }
    return retVal;
}

bool BlobManager::generateKey(std::vector<uint8_t>& keyBlob)
{
    bool retVal = true;
    ErrorCode error = ErrorCode::OK;
    KeyCharacteristics keyCharacs;

    KeyParameter paramAlgorithm = {Tag::ALGORITHM, {Algorithm::RSA}, {}};
    KeyParameter paramKeysize = {Tag::KEY_SIZE, {}, {}};
    paramKeysize.f.longInteger = KEY_SIZE_RSA;

    KeyParameter paramPurposeSign    = {Tag::PURPOSE, {}, {}};
    paramPurposeSign.f.purpose       = KeyPurpose::SIGN;
    KeyParameter paramPurposeVerify  = {Tag::PURPOSE, {}, {}};
    paramPurposeVerify.f.purpose     = KeyPurpose::VERIFY;

    KeyParameter paramDigest4        = {Tag::DIGEST, {}, {}};
    paramDigest4.f.digest            = Digest::SHA_2_256;
    KeyParameter paramDigest6        = {Tag::DIGEST, {}, {}};
    paramDigest6.f.digest            = Digest::SHA_2_512;

    KeyParameter paramAuth = {Tag::NO_AUTH_REQUIRED, {}, {}};
    paramAuth.f.boolValue = true;

    KeyParameter paramRSAPublicExponent = {Tag::RSA_PUBLIC_EXPONENT, {}, {}};
    paramRSAPublicExponent.f.longInteger = PUBLIC_EXPONENT;

    hidl_vec<KeyParameter> keyParams = {paramAlgorithm, paramKeysize,
                                        paramPurposeSign, paramPurposeVerify,
                                        paramRSAPublicExponent,
                                        paramDigest4, paramDigest6, paramAuth};

    auto genKey_cb = [&] (ErrorCode _error, hidl_vec<uint8_t> _keyBlob, KeyCharacteristics _keyCharacs)
    {
        error = _error;
        keyBlob = _keyBlob;
        keyCharacs = _keyCharacs;
    };

    androidKeymaster->generateKey(keyParams, genKey_cb);
    if(error != ErrorCode::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "FAILURE (Can't generate Key: %d)", static_cast<int>(error));
        retVal  = false;
    }
    return retVal;
};

bool BlobManager::attestKey(const std::vector<uint8_t>& keyBlob)
{
    bool retVal = true;
    ErrorCode error = ErrorCode::OK;
    hidl_vec<hidl_vec<uint8_t>> certChain;
    hidl_vec<uint8_t> blob(keyBlob);

    auto attestKey_cb = [&] (ErrorCode _error, const ::android::hardware::hidl_vec<::android::hardware::hidl_vec<uint8_t>>& _certChain)
    {
        error = _error;
        certChain = _certChain;
    };

    const std::string strChalenge = "challenge";
    const std::string strId = "foo";
    std::vector<uint8_t> challenge(strChalenge.begin(), strChalenge.end());
    KeyParameter paramAttestChallenge = {Tag::ATTESTATION_CHALLENGE, {}, hidl_vec<uint8_t> (challenge)};
    std::vector<uint8_t> appId(strId.begin(), strId.end());
    KeyParameter paramAttestAppId = {Tag::ATTESTATION_APPLICATION_ID, {}, hidl_vec<uint8_t> (appId)};

    hidl_vec<KeyParameter> keyParamsAttest = {paramAttestChallenge, paramAttestAppId};

    androidKeymaster->attestKey(blob, keyParamsAttest, attestKey_cb);
    if(error != ErrorCode::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "FAILURE (Attest Key error: %d)", static_cast<int>(error));
        retVal = false;
    }
    return retVal;
};

bool BlobManager::deleteKey(const std::vector<uint8_t>& keyBlob)
{
    bool retVal = false;
    if (!keyBlob.empty())
    {
        retVal = true;
        hidl_vec<uint8_t> blob(keyBlob);
        ErrorCode error = androidKeymaster->deleteKey(blob);
        if (error != ErrorCode::OK)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "FAILURE (Delete Key failed: %d)", static_cast<int>(error));
            retVal = false;
        }
    }
    return retVal;
};

} // libkeyinstallcommon
} // ahu
} // mitsubishielectric
} // com
