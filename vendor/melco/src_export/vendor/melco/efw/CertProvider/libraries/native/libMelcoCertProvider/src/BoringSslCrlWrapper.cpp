/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BoringSslCrlWrapper.h"
#include "MelcoCertProviderLog.h"

#include <openssl/pem.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

using namespace com::mitsubishielectric::ahu::common;

BoringSslCrlWrapper::BoringSslCrlWrapper(const std::vector<uint8_t>& crlData):
    mCrl(createX509Crl(crlData))
{
}

bssl::UniquePtr<X509_CRL> BoringSslCrlWrapper::createX509Crl(const std::vector<uint8_t> &crlData)
{
    bool res = true;
    bssl::UniquePtr<BIO> bio;
    bssl::UniquePtr<X509_CRL> crl;

    bio.reset(BIO_new_mem_buf(crlData.data(), crlData.size()));
    if (nullptr == bio)
    {
        res = false;
        MLOGW(pki_certprovider_lib, UnableToCreateNewCRLBIOBufError,
              ERR_error_string(ERR_get_error(), NULL));
    }

    if (res)
    {
        crl.reset(PEM_read_bio_X509_CRL(bio.get(), NULL, NULL, NULL));
        if (nullptr == crl)
        {
            BIO_reset(bio.get());
            crl.reset(d2i_X509_CRL_bio(bio.get(), NULL));
            if (nullptr == crl)
            {
                MLOGW(pki_certprovider_lib, UnableToCreateNewCRLX509Error,
                      ERR_error_string(ERR_get_error(), NULL));
            }
        }
    }

    return crl;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
