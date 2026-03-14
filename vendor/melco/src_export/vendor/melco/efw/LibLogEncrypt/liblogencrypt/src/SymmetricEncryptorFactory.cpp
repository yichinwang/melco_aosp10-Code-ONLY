/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SymmetricSecret.h"
#include "SymmetricEncryptor.h"
#include "SymmetricEncryptorFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

std::unique_ptr<ICrypto> SymmetricEncryptorFactory::getCryptoOperation() const
{
   return std::make_unique<SymmetricEncryptor>();
}

std::unique_ptr<ISecret> SymmetricEncryptorFactory::getSecret() const
{
    return std::make_unique<SymmetricSecret>();
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
