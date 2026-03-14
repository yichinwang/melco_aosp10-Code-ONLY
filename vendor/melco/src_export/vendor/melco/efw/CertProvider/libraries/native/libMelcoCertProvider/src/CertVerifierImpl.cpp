/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <regex>
#include "ICertificateChain.h"
#include "CertVerifierImpl.h"
#include "MelcoCertProviderLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

CertVerifierImpl::CertVerifierImpl(std::unique_ptr<ICtx> ctx, std::unique_ptr<IStore> store,
                                   std::unique_ptr<ICertificate> cert,
                                   std::unique_ptr<ICertificateChain> chain,
                                   std::unique_ptr<ICrlStack> crlStack)
{
    mCtx = std::move(ctx);
    mStore = std::move(store);
    mCertificate = std::move(cert);
    mUntrustedChain = std::move(chain);
    mCrlStack = std::move(crlStack);

    mIsCertStoreLoad = false;
    mIsCertSet = false;
}

bool CertVerifierImpl::init(const std::string& pathToStore)
{
    mIsCertStoreLoad = mStore->loadCertStore(pathToStore);
    if (!mIsCertStoreLoad)
    {
        MLOGW(pki_certprovider_lib, CertStoreLoadError);
    }
    return mIsCertStoreLoad;
}

CertificateProcessingResult CertVerifierImpl::setCertificate(const std::vector<uint8_t> &cert)
{
    auto res = CertificateProcessingResult::OK;
    mIsCertSet = true;
    if (!mCertificate->setCertificate(cert))
    {
        mIsCertSet = false;
        MLOGW(pki_certprovider_lib, CertSetError);
        res = CertificateProcessingResult::INTERNAL_ERROR;
    }
    return res;
}

CertificateProcessingResult CertVerifierImpl::addCertificateToChain(
        const std::vector<uint8_t> &certData)
{
    auto res = CertificateProcessingResult::OK;

    if (!mUntrustedChain->pushBack(certData))
    {
        MLOGW(pki_certprovider_lib, CertSetError);
        res = CertificateProcessingResult::INTERNAL_ERROR;
    }

    return res;
}

CertificateProcessingResult CertVerifierImpl::verifyIssuerName(const std::string& issuerName,
                                                               StrCheckType strCheckType) const
{
    auto res = CertificateProcessingResult::OK;

    if (mIsCertSet)
    {
        switch (strCheckType) {
        case StrCheckType::STRING_COMPARE:
            if (!verifyParameters(mCertificate->getIssuerName(), issuerName))
            {
                MLOGW(pki_certprovider_lib, IssuerCompareError);
                res = CertificateProcessingResult::ISSUER_NAME_INVALID;
            }
            break;
        case StrCheckType::REGEXP:
            if (!verifyParametersRegexp(mCertificate->getIssuerName(), issuerName))
            {
                MLOGW(pki_certprovider_lib, IssuerCompareError);
                res = CertificateProcessingResult::ISSUER_NAME_INVALID;
            }
            break;
        default:
            res = CertificateProcessingResult::INTERNAL_ERROR;
            break;
        }
    }
    else
    {
        MLOGW(pki_certprovider_lib, CertVerifierNotInitialized);
        res = CertificateProcessingResult::INTERNAL_ERROR;
    }
    return res;
}

CertificateProcessingResult CertVerifierImpl::verifySubjectName(const std::string& subjectName,
                                                                StrCheckType strCheckType) const
{
    auto res = CertificateProcessingResult::OK;

    if (mIsCertSet)
    {
        switch (strCheckType) {
        case StrCheckType::STRING_COMPARE:
            if (!verifyParameters( mCertificate->getSubjectName(), subjectName))
            {
                res = CertificateProcessingResult::SUBJECT_NAME_INVALID;
            }
            break;
        case StrCheckType::REGEXP:
            if (!verifyParametersRegexp(mCertificate->getSubjectName(), subjectName))
            {
                res = CertificateProcessingResult::SUBJECT_NAME_INVALID;
            }
            break;
        default:
            res = CertificateProcessingResult::INTERNAL_ERROR;
            break;
        }
    }
    else
    {
        MLOGW(pki_certprovider_lib, CertVerifierNotInitialized);
        res = CertificateProcessingResult::INTERNAL_ERROR;
    }

    return res;
}

CertificateProcessingResult CertVerifierImpl::verifyCertificate(
        CertRevocCheckType certRevocCheckType) const
{
    auto res = CertificateProcessingResult::OK;
    auto crlDownloaded = false;

    if (true == mIsCertSet && true == mIsCertStoreLoad)
    {
        if (CertRevocCheckType::CRL_CHECK_DOWNLOAD == certRevocCheckType)
        {
            crlDownloaded = mCrlStack->downloadCrl(mCertificate->getCrlUrls());
        }

        if (crlDownloaded || certRevocCheckType == CertRevocCheckType::CRL_CHECK_STORAGE)
        {
            if(!mStore->enableCheckCrlFlag())
            {
                res = CertificateProcessingResult::INTERNAL_ERROR;
            }
        }

        if (res == CertificateProcessingResult::OK)
        {
            if (!mCtx->init(mStore.get(), mCertificate.get(), mUntrustedChain.get()))
            {
                res = CertificateProcessingResult::INTERNAL_ERROR;
            }
        }

        if (res == CertificateProcessingResult::OK && crlDownloaded)
        {
            mCtx->setCrlStack(mCrlStack.get());
        }

        if (res == CertificateProcessingResult::OK)
        {
            res = mCtx->verify();
        }

        mCtx->cleanup();
    }
    else
    {
        MLOGW(pki_certprovider_lib, CertVerifierNotInitialized);
        res = CertificateProcessingResult::INTERNAL_ERROR;
    }
    return res;
}


bool CertVerifierImpl::verifyParameters(const std::string &actual,
                                        const std::string &expected) const
{
    return expected.compare(actual) == 0;
}

bool CertVerifierImpl::verifyParametersRegexp(const std::string &actual,
                                              const std::string &expected) const
{
    std::regex expectedRegex(expected);
    return std::regex_match(actual, expectedRegex);
}



} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
