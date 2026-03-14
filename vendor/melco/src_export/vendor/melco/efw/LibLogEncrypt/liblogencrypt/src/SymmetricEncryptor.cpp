/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogEncLog.h"
#include "SymmetricEncryptor.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {


const uint32_t buffSize = 2048;

SymmetricEncryptor::SymmetricEncryptor()
{
    mCtx.reset(EVP_CIPHER_CTX_new());
}

bool SymmetricEncryptor::begin(const std::vector<uint8_t>& key, const std::vector<uint8_t>& iv)
{
    bool res = true;
    if (EVP_EncryptInit_ex(mCtx.get(), EVP_aes_256_cbc(), NULL, key.data(), iv.data()) == 0)
    {
        MLOGW(sec_log_enc, InitFailed);
        res = false;
    }
    return res;
}

bool SymmetricEncryptor::update(const std::vector<uint8_t>& in, std::vector<uint8_t>& out)
{
    bool res = true;
    uint8_t buf[buffSize];
    int32_t len = 0;
    if (EVP_EncryptUpdate(mCtx.get(), &buf[0], &len, in.data(), in.size()) == 0)
    {
        MLOGW(common::FunctionID::sec_log_enc, EncryptFailed);
        res = false;
    }
    out = std::vector<uint8_t>(buf, buf + len);
    return res;
}

bool SymmetricEncryptor::finish(std::vector<uint8_t>& out)
{
    bool res = true;
    uint8_t buf[buffSize];
    int32_t len = 0;
    if (EVP_EncryptFinal_ex(mCtx.get(), &buf[0], &len) == 0)
    {
        MLOGW(common::FunctionID::sec_log_enc, FinalFailed);
        res = false;
    }
    out = std::vector<uint8_t>(buf, buf + len);
    return res;
}

void SymmetricEncryptor::abort()
{
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
