/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BoringSslCertWrapper.h"
#include "BoringSslCertChainWrapper.h"
#include "BoringSslCrlWrapper.h"

#include "BoringSslCertWrapper.h"
#include "MelcoCertProviderLog.h"

#include <openssl/stack.h>

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

BoringSslCertChainWrapper::BoringSslCertChainWrapper()
{
    mChain.reset(sk_X509_new_null());
}

bool BoringSslCertChainWrapper::pushBack(const std::vector<uint8_t> &certData)
{
    bool retVal = true;

    BoringSslCertWrapper certWrapper(certData);

    if (nullptr == mChain.get() || nullptr == certWrapper.get())
    {
        retVal = false;
    }

    if (retVal && sk_X509_push(mChain.get(), certWrapper.release()) == 0)
    {
        retVal = false;
    }

    if (!retVal)
    {
        MLOGE(pki_certprovider_lib, CertAddError);
    }

    return retVal;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
