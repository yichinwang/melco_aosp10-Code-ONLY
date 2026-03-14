/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Type.h"
#include "LogEncLog.h"
#include "KeyMasterWrapper.h"
#include "AsymmetricDecryptor.h"

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::libkeymasterwrapper;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

bool AsymmetricDecryptor::begin(const std::vector<uint8_t>& key,
                                const std::vector<uint8_t>& iv)
{
    bool res = true;

    std::vector<int8_t> rsaKey(key.begin(), key.end());
    std::vector<int8_t> rsaIv(iv.begin(), iv.end());

    KeyMasterWrapper keyMasterWrapper;

    uint32_t operationRes = keyMasterWrapper.begin(Algorithm::RSA, Purpose::DECRYPT, rsaKey,
                                                   rsaIv, mOperationHandle);
    if (0 != operationRes)
    {
        MLOGW(sec_log_enc, InitFailed);
        res = false;
    }
    return res;
}

bool AsymmetricDecryptor::update(const std::vector<uint8_t>& in, std::vector<uint8_t>& out)
{
    bool res = true;
    int64_t inputConsumed = 0;

    std::vector<int8_t> mIn(in.begin(), in.end());
    std::vector<int8_t> mOut;

    KeyMasterWrapper keyMasterWrapper;

    uint32_t operationRes = keyMasterWrapper.update(mOperationHandle, mIn, inputConsumed, mOut);
    if (0 != operationRes)
    {
        MLOGW(sec_log_enc, DecryptFailed);
        res = false;
    }

    out = std::vector<uint8_t>(mOut.begin(), mOut.end());

    return res;
}

bool AsymmetricDecryptor::finish(std::vector<uint8_t>& out)
{
    bool res = true;

    std::vector<int8_t> mIn;
    std::vector<int8_t> mSign;
    std::vector<int8_t> mOut;

    KeyMasterWrapper keyMasterWrapper;

    uint32_t operationRes = keyMasterWrapper.finish(mOperationHandle, mIn, mSign, mOut);
    if (0 != operationRes)
    {
        MLOGW(sec_log_enc, FinalFailed);
        res = false;
    }
    else
    {
        out = std::vector<uint8_t>(mOut.begin(), mOut.end());
    }

    return res;
}

void AsymmetricDecryptor::abort()
{
    KeyMasterWrapper keyMasterWrapper;
    keyMasterWrapper.abort(mOperationHandle);
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
