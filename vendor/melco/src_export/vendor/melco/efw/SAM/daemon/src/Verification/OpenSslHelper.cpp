/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenSslHelper.h"
#include "DAuthDaemonLog.h"
#include <openssl/pem.h>
#include <openssl/x509.h>
#include <stdio.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

OpenSslHelper::OpenSslHelper(std::shared_ptr<mcp::IMelcoCertProvider> certProvider)
    : mcp(certProvider)
{
    mcp->init(mcp::ConfigType::SAM);
}

VerifyResult OpenSslHelper::verifyFileSignature(const FileData& confFile,
                                                const FileData& crt,
                                                const FileData& sig) const
{
    VerifyResult verifyRes = VerifyResult::CERTIFICATE_NOT_VALID;

    if (mcp->verifyCertificateUsingOEMChain(crt) == mcp::CertificateProcessingResult::OK)
    {
        MLOGD(LogFuncId::DAUTH, CertVerificationSucceeded);
        verifyRes = verifySigAgainstCrt(confFile, crt, sig);
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, CertVerificationFailed);
    }

    return verifyRes;
}

VerifyResult OpenSslHelper::verifySigAgainstCrt(const FileData& confFile,
                                                const FileData& crt,
                                                const FileData& sig) const
{
    VerifyResult verifyRes = VerifyResult::SIGNATURE_NOT_VALID;

    bssl::UniquePtr<EVP_MD_CTX> ctx(EVP_MD_CTX_create());
    auto pkey = getKeyFromCrt(crt);

    if ((EVP_DigestVerifyInit(ctx.get(), nullptr, EVP_sha256(), nullptr, pkey.get()) == 1)
        && (EVP_DigestVerifyUpdate(ctx.get(), confFile.data(), confFile.size()) == 1)
        && (EVP_DigestVerifyFinal(ctx.get(), sig.data(), sig.size()) == 1))
    {
        verifyRes = VerifyResult::VERIFIED;
        MLOGD(LogFuncId::DAUTH, SignVerificationSucceeded);
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, SignVerificationFailed);
    }

    return verifyRes;
}

bssl::UniquePtr<EVP_PKEY> OpenSslHelper::getKeyFromCrt(const FileData& crtBuf) const
{
    bssl::UniquePtr<EVP_PKEY> pkey = nullptr;
    bssl::UniquePtr<BIO> bio = nullptr;
    bssl::UniquePtr<X509> crt = nullptr;

    const uint8_t *data = crtBuf.data();
    bio.reset(BIO_new_mem_buf(data, crtBuf.size()));
    if (bio != nullptr)
    {
        crt.reset(PEM_read_bio_X509(bio.get(), NULL, NULL, NULL));
        if (crt != nullptr)
        {
            pkey.reset(X509_get_pubkey(crt.get()));
        }
        else
        {
            MLOGW(LogFuncId::DAUTH, X509AllocationFailed);
        }
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, BioAllocationFailed);
    }

    return pkey;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
