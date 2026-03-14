/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogEncLog.h"
#include "SymmetricSecret.h"

#include <openssl/rand.h>

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

namespace {

const uint32_t aesKeySize = 32;
const uint32_t aesBlockSize = 16;

}

std::vector<uint8_t> SymmetricSecret::generateKey() const
{
    uint8_t buf[aesKeySize];
    if (RAND_bytes(&buf[0], aesKeySize) == 0)
    {
        MLOGW(sec_log_enc, RandKeyFailed);
    }
    return std::vector<uint8_t> (buf, buf + aesKeySize);
}

std::vector<uint8_t> SymmetricSecret::generateIv() const
{
    uint8_t buf[aesBlockSize];
    if (RAND_bytes(&buf[0], aesBlockSize) == 0)
    {
        MLOGW(sec_log_enc, RandIVFailed);
    }
    return std::vector<uint8_t> (buf, buf + aesBlockSize);
}

std::vector<uint8_t> SymmetricSecret::getKey() const
{
    return generateKey();
}

std::vector<uint8_t> SymmetricSecret::getIv() const
{
    return generateIv();
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
