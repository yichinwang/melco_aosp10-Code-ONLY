/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogEncLog.h"
#include "LogEncryptionImpl.h"
#include "FileReader.h"
#include <memory>
#include <unistd.h>

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

const uint32_t buffSize = 2048;
static const unsigned int GET_KEY_ATTEMPTS = 10;              ///< Attempts to get rsa key; GET_KEY_ATTEMPTS value sets as required in CACDF-145913 task
static const unsigned int KEY_VERIF_ATTEMPTS = 5;             ///< Attempts to rewrite key on storage
static constexpr unsigned int PAUSE_ATTEMPTS = 500 * 1000;    ///< Pause between attempts (microsec)

LogEncryptionImpl::LogEncryptionImpl(ICryptoFactory& asymmetricFactory,
                                     ICryptoFactory& symmetricFactory,
                                     ICryptoFactory& asymmetricDecFactory)
{
    mAsymmetricEnc = asymmetricFactory.getCryptoOperation();
    mAsymmetricSecret = asymmetricFactory.getSecret();

    mSymmetricEnc = symmetricFactory.getCryptoOperation();
    mSymmetricSecret = symmetricFactory.getSecret();

    mAsymmetricDec = asymmetricDecFactory.getCryptoOperation();
    mAsymmetricDecSecret = asymmetricDecFactory.getSecret();
}

EncryptError LogEncryptionImpl::encryptLogFile(IFileReader& plainLog,
                                               IFileWriter& protectedLog,
                                               IFileWriter& protectedKey,
                                               IFileReader& keyFile)
{
    EncryptError res = EncryptError::OK;

    plainLog.openFile();
    protectedLog.openFile();
    res = encryptLog(plainLog, protectedLog);
    plainLog.closeFile();
    protectedLog.closeFile();
    if(EncryptError::OK == res)
    {
        std::vector<uint8_t> rsaKey;
        for(unsigned int i = GET_KEY_ATTEMPTS; i > 0; i--)
        {
            res = getAsymmetricSecret(rsaKey);
            if (EncryptError::OK != res)
            {
                usleep(PAUSE_ATTEMPTS);
            }
            else
            {
                break;
            }
        }

        if (EncryptError::OK == res)
        {
            for(unsigned int i = KEY_VERIF_ATTEMPTS; i > 0; i--)
            {
                protectedKey.openFile();
                res = encryptKey(protectedKey, rsaKey);
                protectedKey.closeFile();
                if (EncryptError::OK != res)
                {
                    continue;
                }

                keyFile.openFile();
                res = decryptKey(keyFile, rsaKey);
                keyFile.closeFile();
                if (EncryptError::OK != res)
                {
                    MLOGW(sec_log_enc, DecryptFailed);
                    usleep(PAUSE_ATTEMPTS);
                }
                else
                {
                    break;
                }
            }
        }
    }
    return res;
}

EncryptError LogEncryptionImpl::encryptLog(IFileReader& plainLog, IFileWriter& protectedLog)
{
    EncryptError logEncRes = EncryptError::OK;


    logEncRes = getSymmetricSecret(mAesKey, mAesIv);


    if (EncryptError::OK == logEncRes)
    {
        logEncRes = symmetricBegin(mAesKey, mAesIv);
    }

    if (EncryptError::OK == logEncRes)
    {
        logEncRes = symmetricUpdate(plainLog, protectedLog);
    }

    if (EncryptError::OK == logEncRes)
    {
        logEncRes = symmetricFinish(protectedLog);
    }

    return logEncRes;
}

EncryptError LogEncryptionImpl::getSymmetricSecret(std::vector<uint8_t>& key,
                                                   std::vector<uint8_t>& iv)
{
    EncryptError res = EncryptError::OK;
    key = mSymmetricSecret->getKey();
    iv = mSymmetricSecret->getIv();
    if (key.empty() || iv.empty())
    {
        res = EncryptError::SYM_KEY_ERROR;
    }
    return res;
}

EncryptError LogEncryptionImpl::symmetricBegin(const std::vector<uint8_t>& key,
                                               const std::vector<uint8_t>& iv)
{
    EncryptError res = EncryptError::OK;
    if (!mSymmetricEnc->begin(key, iv))
    {
        MLOGW(sec_log_enc, EncryptAes);
        res = EncryptError::SYM_ENC_ERROR;
    }
    return res;
}

EncryptError LogEncryptionImpl::symmetricUpdate(IFileReader& plainLog,
                                                IFileWriter& protectedLog)
{
    uint8_t plainText[buffSize];
    size_t len = 0;
    EncryptError res = EncryptError::OK;

    if (!plainLog.isOpen())
    {
        MLOGW(sec_log_enc, FileOpenFailed, plainLog.getFileName().c_str());
        res = EncryptError::OPEN_FILE_ERROR;
    }

    if (!protectedLog.isOpen())
    {
        MLOGW(sec_log_enc, FileOpenFailed, protectedLog.getFileName().c_str());
        res = EncryptError::OPEN_FILE_ERROR;
    }

    while (EncryptError::OK == res && 0 != (len = plainLog.readData(plainText, buffSize)))
    {
        std::vector<uint8_t> plainTextVec(plainText, plainText + len);
        std::vector<uint8_t> encText;
        if (mSymmetricEnc->update(plainTextVec, encText))
        {
            if(encText.size() != protectedLog.writeData(encText.data(), encText.size()))
            {
                MLOGW(sec_log_enc, WriteFileOutput);
                res = EncryptError::WRITE_LOG_ERROR;
            }
        }
        else
        {
            MLOGW(sec_log_enc, EncryptAes);
            res = EncryptError::SYM_ENC_ERROR;
        }
    }

    return res;
}

EncryptError LogEncryptionImpl::symmetricFinish(IFileWriter& protectedLog)
{
    EncryptError res = EncryptError::OK;
    std::vector<uint8_t> encText;

    if (!protectedLog.isOpen())
    {
        MLOGW(sec_log_enc, FileOpenFailed, protectedLog.getFileName().c_str());
        res = EncryptError::OPEN_FILE_ERROR;
    }

    if(EncryptError::OK == res)
    {
        if(mSymmetricEnc->finish(encText))
        {
            if(encText.size() != protectedLog.writeData(encText.data(), encText.size()))
            {
                MLOGW(sec_log_enc, WriteFileOutput);
                res = EncryptError::WRITE_LOG_ERROR;
            }
        }
        else
        {
            MLOGW(sec_log_enc, EncryptAes);
            res = EncryptError::SYM_ENC_ERROR;
        }
    }
    return res;
}

EncryptError LogEncryptionImpl::encryptKey(IFileWriter& protectedKey, const std::vector<uint8_t>& rsaKey)
{
    EncryptError logEncRes = EncryptError::OK;

    logEncRes = asymmetricBegin(rsaKey);

    if (logEncRes == EncryptError::OK)
    {
        std::vector<uint8_t> keyAndIv;
        std::copy(std::begin(mAesKey), std::end(mAesKey), std::back_inserter(keyAndIv));
        std::copy(std::begin(mAesIv), std::end(mAesIv), std::back_inserter(keyAndIv));

        logEncRes = asymmetricUpdate(keyAndIv, protectedKey);
    }

    if (logEncRes == EncryptError::OK)
    {
        logEncRes = asymmetricFinish(protectedKey);
    }

    return logEncRes;
}

EncryptError LogEncryptionImpl::decryptKey(IFileReader& protectedKey, const std::vector<uint8_t>& rsaKey)
{
    EncryptError logEncRes = EncryptError::OK;

    logEncRes = asymmetricDecBegin(rsaKey);

    if (EncryptError::OK == logEncRes)
    {
        logEncRes = asymmetricDecUpdate(protectedKey);
    }

    if (EncryptError::OK == logEncRes)
    {
        logEncRes = asymmetricDecFinish();
    }

    return logEncRes;
}

EncryptError LogEncryptionImpl::getAsymmetricSecret(std::vector<uint8_t>& key)
{
    EncryptError res = EncryptError::OK;
    key = mAsymmetricSecret->getKey();
    if (key.empty())
    {
        MLOGW(sec_log_enc, FailedToUseKeys);
        res = EncryptError::ASYM_KEY_ERROR;
    }
    return res;
}

EncryptError LogEncryptionImpl::asymmetricBegin(const std::vector<uint8_t>& key)
{
    EncryptError res = EncryptError::OK;
    std::vector<uint8_t> iv;
    if (!mAsymmetricEnc->begin(key, iv))
    {
        MLOGW(sec_log_enc, EncryptRsa);
        res = EncryptError::ASYM_ENC_ERROR;
    }
    return res;
}

EncryptError LogEncryptionImpl::asymmetricDecBegin(const std::vector<uint8_t>& key)
{
    EncryptError res = EncryptError::OK;
    std::vector<uint8_t> iv;
    if (!mAsymmetricDec->begin(key, iv))
    {
        MLOGW(sec_log_enc, DecryptRsa);
        res = EncryptError::ASYM_DEC_ERROR;
    }
    return res;
}

EncryptError LogEncryptionImpl::asymmetricUpdate(const std::vector<uint8_t>& data,
                                                 IFileWriter& protectedKey)
{
    EncryptError res = EncryptError::OK;

    if (!protectedKey.isOpen())
    {
        MLOGW(sec_log_enc, FileOpenFailed, protectedKey.getFileName().c_str());
        res = EncryptError::OPEN_FILE_ERROR;
    }

    if (EncryptError::OK == res)
    {
        std::vector<uint8_t> encText;
        if (mAsymmetricEnc->update(data, encText))
        {
            if(encText.size() != protectedKey.writeData(encText.data(), encText.size()))
            {
                mAsymmetricEnc->abort();
                MLOGW(sec_log_enc, WriteFileKey);
                res = EncryptError::WRITE_KEY_ERROR;
            }
        }
        else
        {
            MLOGW(sec_log_enc, EncryptRsa);
            res = EncryptError::ASYM_ENC_ERROR;
        }
    }
    return res;
}

EncryptError LogEncryptionImpl::asymmetricDecUpdate(IFileReader& protectedKey)
{
    EncryptError res = EncryptError::OK;

        if (!protectedKey.isOpen())
        {
            MLOGW(sec_log_enc, FileOpenFailed, protectedKey.getFileName().c_str());
            res = EncryptError::OPEN_FILE_ERROR;
        }

        if (EncryptError::OK == res)
        {
            auto size = protectedKey.getSize();
            std::vector<uint8_t> decText(size);

            if(size == 0 || size != protectedKey.readData(decText.data(), size))
            {
                mAsymmetricDec->abort();
                MLOGW(sec_log_enc, ReadFileKey);
                res = EncryptError::READ_KEY_ERROR;
            }

            std::vector<uint8_t> decKeyAndIv;

            if (mAsymmetricDec->update(decText, decKeyAndIv))
            {
                std::vector<uint8_t> keyAndIv;
                std::copy(std::begin(mAesKey), std::end(mAesKey), std::back_inserter(keyAndIv));
                std::copy(std::begin(mAesIv), std::end(mAesIv), std::back_inserter(keyAndIv));

                bool result = std::equal(decKeyAndIv.begin(), decKeyAndIv.end(), keyAndIv.begin());
                if (!result)
                {
                    MLOGW(sec_log_enc, ReadFileKey);
                    res = EncryptError::DEC_PLD_ERROR;
                }
            }
            else
            {
                MLOGW(sec_log_enc, EncryptRsa);
                res = EncryptError::ASYM_DEC_ERROR;
            }
        }

    return res;
}

EncryptError LogEncryptionImpl::asymmetricFinish(IFileWriter& protectedKey)
{
    EncryptError res = EncryptError::OK;

    if (!protectedKey.isOpen())
    {
        MLOGW(sec_log_enc, FileOpenFailed, protectedKey.getFileName().c_str());
        res = EncryptError::OPEN_FILE_ERROR;
    }

    if (EncryptError::OK == res)
    {
        std::vector<uint8_t> encText;
        if (mAsymmetricEnc->finish(encText))
        {
            if(encText.size() != protectedKey.writeData(encText.data(), encText.size()))
            {
                MLOGW(sec_log_enc, WriteFileKey);
                res = EncryptError::WRITE_KEY_ERROR;
            }
        }
        else
        {
            MLOGW(sec_log_enc, EncryptRsa);
            res = EncryptError::ASYM_ENC_ERROR;
        }
    }

    return res;
}

EncryptError LogEncryptionImpl::asymmetricDecFinish()
{
    EncryptError res = EncryptError::OK;

    std::vector<uint8_t> decText;

        if (mAsymmetricDec->finish(decText))
        {
            res = EncryptError::OK;
        }
        else
        {
            MLOGW(sec_log_enc, DecryptRsa);
            res = EncryptError::ASYM_DEC_ERROR;
        }

    return res;
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
