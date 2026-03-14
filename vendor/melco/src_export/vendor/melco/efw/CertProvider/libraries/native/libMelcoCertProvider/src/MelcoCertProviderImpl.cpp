/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigManager.h"
#include "MelcoCertProviderImpl.h"
#include "MelcoCertProviderLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

MelcoCertProviderImpl::MelcoCertProviderImpl(std::unique_ptr<ICertVerifier> certVerifier,
                                             std::unique_ptr<IConfigReader> cfgReader):
     mCertVerifier(std::move(certVerifier)), mConfigReader(std::move(cfgReader))
{
}

bool MelcoCertProviderImpl::addCertToChain(const std::vector<uint8_t> &certData)
{
    auto res = false;
    if (mIsProperlyInitialized)
    {
        if (CertificateProcessingResult::OK == mCertVerifier->addCertificateToChain(certData)) {
            res = true;
        }
    } else
    {
        MLOGW(pki_certprovider_lib, CertProviderImplNotInitialized);
    }
    return res;
}

bool MelcoCertProviderImpl::setSubjectName(const std::string &subjectName)
{
    auto res = false;
    if (mIsProperlyInitialized)
    {
        mSubjectName = subjectName;
        res = true;
    } else
    {
        MLOGW(pki_certprovider_lib, CertProviderImplNotInitialized);
    }
    return res;
}

bool MelcoCertProviderImpl::init(ConfigType config)
{
    auto res = true;
    mConfigManager = std::make_unique<ConfigManager>(config);

    if (!mConfigReader->init(mConfigManager->getConfigFilePath()))
    {
        MLOGE(pki_certprovider_lib, ConfigInitError, static_cast<int>(config));
        res = false;
    }

    if (res)
    {
        if (!mCertVerifier->init(mConfigManager->getCertStorePath()))
        {
           MLOGE(pki_certprovider_lib, CertVerifierInitError, static_cast<int>(config));
           res = false;
        }
    }

    mIsProperlyInitialized = res;

    if (res) {
        MLOGD(pki_certprovider_lib, CertProviderInit);
    }

    return res;
}

CertificateProcessingResult MelcoCertProviderImpl::verifyCertificateUsingOEMChain(
        const std::vector<uint8_t> &certData) const
{
    auto res = CertificateProcessingResult::INTERNAL_ERROR;
    if (mIsProperlyInitialized)
    {
        auto issuerName = mConfigReader->getIssuerName();
        auto subjectName = mConfigReader->getSubjectName();

        res = mCertVerifier->setCertificate(certData);
        if (res != CertificateProcessingResult::OK)
        {
            MLOGW(pki_certprovider_lib, CertSetError);
        }
        else
        {
            MLOGD(pki_certprovider_lib, CertSetSuccess);
        }

        if (res == CertificateProcessingResult::OK)
        {
            res = mCertVerifier->verifyIssuerName(issuerName, mConfigManager->getStrCheckType());
            if (res != CertificateProcessingResult::OK)
            {

                MLOGW(pki_certprovider_lib, IssuerCompareError);
            }
            else
            {
                MLOGD(pki_certprovider_lib, IssuerCompareSuccess);
            }
        }

        if (res == CertificateProcessingResult::OK)
        {
            std::string realSubjectName;
            if (true == mSubjectName.empty())
                realSubjectName = subjectName;
            else
                realSubjectName = mSubjectName;

            res = mCertVerifier->verifySubjectName(realSubjectName,
                                                   mConfigManager->getStrCheckType());
            if (res != CertificateProcessingResult::OK)
            {
                MLOGW(pki_certprovider_lib, SubjectCompareError);
            }
            else
            {
                MLOGD(pki_certprovider_lib, SubjectCompareSuccess);
            }
        }

        if (res == CertificateProcessingResult::OK)
        {
            res = mCertVerifier->verifyCertificate(mConfigManager->getCertRevocationCheckType());
            if (res != CertificateProcessingResult::OK)
            {
                MLOGW(pki_certprovider_lib, CertVerificationError, static_cast<int>(res));
            }
            else
            {
                MLOGD(pki_certprovider_lib, CertVerificationSuccess, static_cast<int>(res));
            }
        }
    }
    else
    {
        MLOGW(pki_certprovider_lib, CertProviderImplNotInitialized);
    }
    return res;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
