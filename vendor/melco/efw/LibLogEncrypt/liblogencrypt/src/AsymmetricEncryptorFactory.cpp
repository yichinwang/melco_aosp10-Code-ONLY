/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AsymmetricSecret.h"
#include "AsymmetricEncryptor.h"
#include "AsymmetricEncryptorFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

std::unique_ptr<ICrypto> AsymmetricEncryptorFactory::getCryptoOperation() const
{
    return std::make_unique<AsymmetricEncryptor>();
}

std::unique_ptr<ISecret> AsymmetricEncryptorFactory::getSecret() const
{
    return std::make_unique<AsymmetricSecret>();
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
