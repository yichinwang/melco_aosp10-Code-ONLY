/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <openssl/pem.h>
#include <openssl/x509v3.h>

#include "BoringSslCertWrapper.h"
#include "MelcoCertProviderLog.h"



using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

namespace {
    constexpr int max_buff_len = 2048;
}

BoringSslCertWrapper::BoringSslCertWrapper(const std::vector<uint8_t> &cert)
{
    mCert = createX509Cert(cert);
}

BoringSslCertWrapper::BoringSslCertWrapper(X509 *cert) : mCert(cert) {}

std::string BoringSslCertWrapper::getIssuerName() const
{
    std::string issuerName;
    if (nullptr != mCert)
    {
        issuerName = get_param(X509_get_issuer_name, mCert.get());
    }
    MLOGD(pki_certprovider_lib, CertIssuerName, issuerName.c_str());
    return issuerName;
}

std::string BoringSslCertWrapper::getSubjectName() const
{
    std::string subjectName;
    if (nullptr != mCert)
    {
       subjectName = get_param(X509_get_subject_name, mCert.get());
    }
    MLOGD(pki_certprovider_lib, CertSubjectName, subjectName.c_str());
    return subjectName;
}

bool BoringSslCertWrapper::setCertificate(const std::vector<uint8_t> &cert)
{
    bool res = true;
    mCert = createX509Cert(cert);
    if (nullptr == mCert)
    {
        MLOGW(pki_certprovider_lib, CertNotCreate);
        res = false;
    }
    return res;
}


bssl::UniquePtr<X509> BoringSslCertWrapper::createX509Cert(
        const std::vector<uint8_t> &certData) const
{
    bool res = true;
    bssl::UniquePtr<BIO> bio;
    bssl::UniquePtr<X509> certificate;

    bio.reset(BIO_new_mem_buf(certData.data(), certData.size()));
    if (nullptr == bio)
    {
        res = false;
        MLOGW(pki_certprovider_lib, UnableToCreateNewBIOBufError,
              ERR_error_string(ERR_get_error(), NULL));
    }

    if (res)
    {
        certificate.reset(PEM_read_bio_X509(bio.get(), NULL, NULL, NULL));
        if (nullptr == certificate)
        {
            BIO_reset(bio.get());
            certificate.reset(d2i_X509_bio(bio.get(), NULL));
            if (nullptr == certificate)
            {
                MLOGW(pki_certprovider_lib, UnableToCreateNewX509Error,
                      ERR_error_string(ERR_get_error(), NULL));
            }
        }
    }

    return certificate;
}

std::string BoringSslCertWrapper::bio_to_string(const bssl::UniquePtr<BIO> bio,
                                                const int max_len) const
{
    std::string res;
    if (max_len > 0 && max_len <= INT_MAX)
    {
        char buffer[max_len];
        memset(buffer, '\0', max_len);
        BIO_read(bio.get(), buffer, max_len - 1);
        res = std::string(buffer);
    }
    return res;
}

std::string BoringSslCertWrapper::get_param(std::function<X509_NAME*(X509*)> getter,
                                            X509 *cert) const
{
    std::string res;
    if (nullptr != cert)
    {
        bssl::UniquePtr<BIO> name_bio(BIO_new(BIO_s_mem()));
        X509_NAME_print_ex(name_bio.get(), getter(cert), 0, XN_FLAG_ONELINE);
        res = bio_to_string(std::move(name_bio), max_buff_len);
    }
    return res;
}

std::vector<std::string> BoringSslCertWrapper::getCrlUrls() const
{
    std::vector<std::string> urls;
    int nid = NID_crl_distribution_points;
    unsigned int i, j, k;

    STACK_OF(DIST_POINT) *crldp = (STACK_OF(DIST_POINT)*)X509_get_ext_d2i(mCert.get(), nid, NULL,
                                                                          NULL);

    for (i = 0; i < sk_DIST_POINT_num(crldp); i++)
    {
        DIST_POINT *dp = sk_DIST_POINT_value(crldp, i);
        DIST_POINT_NAME *dpn = dp->distpoint;

        //fullname
        if (dpn->type == 0)
        {
            for (j = 0; j < sk_GENERAL_NAME_num(dpn->name.fullname); j++)
            {
                GENERAL_NAME *gen = sk_GENERAL_NAME_value(dpn->name.fullname, j);
                ASN1_IA5STRING *ia5 = gen->d.uniformResourceIdentifier;
                urls.push_back(std::string((char*)ASN1_STRING_data(ia5), ASN1_STRING_length(ia5)));
            }
        }

        //relativename
        else if (dpn->type == 1)
        {
            STACK_OF(X509_NAME_ENTRY) *relativename = dpn->name.relativename;
            for (k = 0; k < sk_X509_NAME_ENTRY_num(relativename); k++)
            {
                X509_NAME_ENTRY *ne = sk_X509_NAME_ENTRY_value(relativename, k);
                ASN1_STRING *data = X509_NAME_ENTRY_get_data(ne);
                urls.push_back(std::string((char*)ASN1_STRING_data(data),
                                           ASN1_STRING_length(data)));
            }
        }
    }
    return urls;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
