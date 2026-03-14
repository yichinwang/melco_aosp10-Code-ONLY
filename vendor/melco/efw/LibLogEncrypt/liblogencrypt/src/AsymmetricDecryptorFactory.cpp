/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AsymmetricSecret.h"
#include "AsymmetricDecryptor.h"
#include "AsymmetricDecryptorFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

std::unique_ptr<ICrypto> AsymmetricDecryptorFactory::getCryptoOperation() const
{
    return std::make_unique<AsymmetricDecryptor>();
}

std::unique_ptr<ISecret> AsymmetricDecryptorFactory::getSecret() const
{
    return std::make_unique<AsymmetricSecret>();
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
