/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <map>

#include "BoringSslCtxWrapper.h"
#include "BoringSslCertWrapper.h"
#include "BoringSslStoreWrapper.h"
#include "BoringSslCertChainWrapper.h"
#include "BoringSslCrlStackWrapper.h"

#include "MelcoCertProviderLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

namespace {

CertificateProcessingResult getVerificationResult(int opensslError)
{
    static const std::map<int, CertificateProcessingResult> errorMap{
        {X509_V_OK                                      , CertificateProcessingResult::OK},
        {X509_V_ERR_UNSPECIFIED                         , CertificateProcessingResult::ERR_UNSPECIFIED},
        {X509_V_ERR_UNABLE_TO_GET_ISSUER_CERT           , CertificateProcessingResult::ERR_UNABLE_TO_GET_ISSUER_CERT},
        {X509_V_ERR_UNABLE_TO_GET_CRL                   , CertificateProcessingResult::ERR_UNABLE_TO_GET_CRL},
        {X509_V_ERR_UNABLE_TO_DECRYPT_CERT_SIGNATURE    , CertificateProcessingResult::ERR_UNABLE_TO_DECRYPT_CERT_SIGNATURE},
        {X509_V_ERR_UNABLE_TO_DECRYPT_CRL_SIGNATURE     , CertificateProcessingResult::ERR_UNABLE_TO_DECRYPT_CRL_SIGNATURE},
        {X509_V_ERR_UNABLE_TO_DECODE_ISSUER_PUBLIC_KEY  , CertificateProcessingResult::ERR_UNABLE_TO_DECODE_ISSUER_PUBLIC_KEY},
        {X509_V_ERR_CERT_SIGNATURE_FAILURE              , CertificateProcessingResult::ERR_CERT_SIGNATURE_FAILURE},
        {X509_V_ERR_CRL_SIGNATURE_FAILURE               , CertificateProcessingResult::ERR_CRL_SIGNATURE_FAILURE},
        {X509_V_ERR_CERT_NOT_YET_VALID                  , CertificateProcessingResult::ERR_CERT_NOT_YET_VALID},
        {X509_V_ERR_CERT_HAS_EXPIRED                    , CertificateProcessingResult::ERR_CERT_HAS_EXPIRED},
        {X509_V_ERR_CRL_NOT_YET_VALID                   , CertificateProcessingResult::ERR_CRL_NOT_YET_VALID},
        {X509_V_ERR_CRL_HAS_EXPIRED                     , CertificateProcessingResult::ERR_CRL_HAS_EXPIRED},
        {X509_V_ERR_ERROR_IN_CERT_NOT_BEFORE_FIELD      , CertificateProcessingResult::ERR_ERROR_IN_CERT_NOT_BEFORE_FIELD},
        {X509_V_ERR_ERROR_IN_CERT_NOT_AFTER_FIELD       , CertificateProcessingResult::ERR_ERROR_IN_CERT_NOT_AFTER_FIELD},
        {X509_V_ERR_ERROR_IN_CRL_LAST_UPDATE_FIELD      , CertificateProcessingResult::ERR_ERROR_IN_CRL_LAST_UPDATE_FIELD},
        {X509_V_ERR_ERROR_IN_CRL_NEXT_UPDATE_FIELD      , CertificateProcessingResult::ERR_ERROR_IN_CRL_NEXT_UPDATE_FIELD},
        {X509_V_ERR_OUT_OF_MEM                          , CertificateProcessingResult::ERR_OUT_OF_MEM},
        {X509_V_ERR_DEPTH_ZERO_SELF_SIGNED_CERT         , CertificateProcessingResult::ERR_DEPTH_ZERO_SELF_SIGNED_CERT},
        {X509_V_ERR_SELF_SIGNED_CERT_IN_CHAIN           , CertificateProcessingResult::ERR_SELF_SIGNED_CERT_IN_CHAIN},
        {X509_V_ERR_UNABLE_TO_GET_ISSUER_CERT_LOCALLY   , CertificateProcessingResult::ERR_UNABLE_TO_GET_ISSUER_CERT_LOCALLY},
        {X509_V_ERR_UNABLE_TO_VERIFY_LEAF_SIGNATURE     , CertificateProcessingResult::ERR_UNABLE_TO_VERIFY_LEAF_SIGNATURE},
        {X509_V_ERR_CERT_CHAIN_TOO_LONG                 , CertificateProcessingResult::ERR_CERT_CHAIN_TOO_LONG},
        {X509_V_ERR_CERT_REVOKED                        , CertificateProcessingResult::ERR_CERT_REVOKED},
        {X509_V_ERR_INVALID_CA                          , CertificateProcessingResult::ERR_INVALID_CA},
        {X509_V_ERR_PATH_LENGTH_EXCEEDED                , CertificateProcessingResult::ERR_PATH_LENGTH_EXCEEDED},
        {X509_V_ERR_INVALID_PURPOSE                     , CertificateProcessingResult::ERR_INVALID_PURPOSE},
        {X509_V_ERR_CERT_UNTRUSTED                      , CertificateProcessingResult::ERR_CERT_UNTRUSTED},
        {X509_V_ERR_CERT_REJECTED                       , CertificateProcessingResult::ERR_CERT_REJECTED},
        {X509_V_ERR_SUBJECT_ISSUER_MISMATCH             , CertificateProcessingResult::ERR_SUBJECT_ISSUER_MISMATCH},
        {X509_V_ERR_AKID_SKID_MISMATCH                  , CertificateProcessingResult::ERR_AKID_SKID_MISMATCH},
        {X509_V_ERR_AKID_ISSUER_SERIAL_MISMATCH         , CertificateProcessingResult::ERR_AKID_ISSUER_SERIAL_MISMATCH},
        {X509_V_ERR_KEYUSAGE_NO_CERTSIGN                , CertificateProcessingResult::ERR_KEYUSAGE_NO_CERTSIGN},
        {X509_V_ERR_UNABLE_TO_GET_CRL_ISSUER            , CertificateProcessingResult::ERR_UNABLE_TO_GET_CRL_ISSUER},
        {X509_V_ERR_UNHANDLED_CRITICAL_EXTENSION        , CertificateProcessingResult::ERR_UNHANDLED_CRITICAL_EXTENSION},
        {X509_V_ERR_KEYUSAGE_NO_CRL_SIGN                , CertificateProcessingResult::ERR_KEYUSAGE_NO_CRL_SIGN},
        {X509_V_ERR_UNHANDLED_CRITICAL_CRL_EXTENSION    , CertificateProcessingResult::ERR_UNHANDLED_CRITICAL_CRL_EXTENSION},
        {X509_V_ERR_INVALID_NON_CA                      , CertificateProcessingResult::ERR_INVALID_NON_CA},
        {X509_V_ERR_PROXY_PATH_LENGTH_EXCEEDED          , CertificateProcessingResult::ERR_PROXY_PATH_LENGTH_EXCEEDED},
        {X509_V_ERR_KEYUSAGE_NO_DIGITAL_SIGNATURE       , CertificateProcessingResult::ERR_KEYUSAGE_NO_DIGITAL_SIGNATURE},
        {X509_V_ERR_PROXY_CERTIFICATES_NOT_ALLOWED      , CertificateProcessingResult::ERR_PROXY_CERTIFICATES_NOT_ALLOWED},
        {X509_V_ERR_INVALID_EXTENSION                   , CertificateProcessingResult::ERR_INVALID_EXTENSION},
        {X509_V_ERR_INVALID_POLICY_EXTENSION            , CertificateProcessingResult::ERR_INVALID_POLICY_EXTENSION},
        {X509_V_ERR_NO_EXPLICIT_POLICY                  , CertificateProcessingResult::ERR_NO_EXPLICIT_POLICY},
        {X509_V_ERR_DIFFERENT_CRL_SCOPE                 , CertificateProcessingResult::ERR_DIFFERENT_CRL_SCOPE},
        {X509_V_ERR_UNSUPPORTED_EXTENSION_FEATURE       , CertificateProcessingResult::ERR_UNSUPPORTED_EXTENSION_FEATURE},
        {X509_V_ERR_UNNESTED_RESOURCE                   , CertificateProcessingResult::ERR_UNNESTED_RESOURCE},
        {X509_V_ERR_PERMITTED_VIOLATION                 , CertificateProcessingResult::ERR_PERMITTED_VIOLATION},
        {X509_V_ERR_EXCLUDED_VIOLATION                  , CertificateProcessingResult::ERR_EXCLUDED_VIOLATION},
        {X509_V_ERR_SUBTREE_MINMAX                      , CertificateProcessingResult::ERR_SUBTREE_MINMAX},
        {X509_V_ERR_APPLICATION_VERIFICATION            , CertificateProcessingResult::ERR_APPLICATION_VERIFICATION},
        {X509_V_ERR_UNSUPPORTED_CONSTRAINT_TYPE         , CertificateProcessingResult::ERR_UNSUPPORTED_CONSTRAINT_TYPE},
        {X509_V_ERR_UNSUPPORTED_CONSTRAINT_SYNTAX       , CertificateProcessingResult::ERR_UNSUPPORTED_CONSTRAINT_SYNTAX},
        {X509_V_ERR_UNSUPPORTED_NAME_SYNTAX             , CertificateProcessingResult::ERR_UNSUPPORTED_NAME_SYNTAX},
        {X509_V_ERR_CRL_PATH_VALIDATION_ERROR           , CertificateProcessingResult::ERR_CRL_PATH_VALIDATION_ERROR},
    };

    auto retVal = CertificateProcessingResult::INTERNAL_ERROR;
    auto it = errorMap.find(opensslError);
    if (it != errorMap.end())
    {
        retVal = it->second;
    }
    return retVal;
}

const char critExtensionOid[] = "1.3.6.1.4.1.29858.3.2.1.2";
const unsigned char critExtensionValue[] = {0x13, 0x03, 0x52, 0x31, 0x4C};
const int critical = 1;

int verify_callback(int ok, X509_STORE_CTX *ctx)
{
    int err = X509_STORE_CTX_get_error(ctx);
    int retVal = ok;
    // React only on the specific kind of issue
    if (!ok && (err == X509_V_ERR_UNHANDLED_CRITICAL_EXTENSION))
    {
        X509 *err_cert = X509_STORE_CTX_get_current_cert(ctx);
        if (err_cert)
        {
            BoringSslCertWrapper certWrapper(err_cert);
            MLOGD(pki_certprovider_lib, VerifyCallBackShowSubjectAndError,
                  certWrapper.getSubjectName(), err);
            // The cleanup shall be done by the caller, so releasing not to mess up
            // with the smart pointers
            (void)certWrapper.release();
        }
        else
        {
            MLOGD(pki_certprovider_lib, VerifyCallBackShowSubjectAndError,
                  "empty certificate", err);
        }

        int lastpos = -1;
        bool foundOurCritExtension = false, noOtherNotProcessedCritExtensions = true;
        do
        {
            lastpos = X509_get_ext_by_critical(err_cert, critical, lastpos);
            if (lastpos != -1)
            {
                X509_EXTENSION *ext = X509_get_ext(err_cert, lastpos);
                if (ext != nullptr)
                {
                    int nid = OBJ_obj2nid(ext->object);
                    MLOGD(pki_certprovider_lib, VerifyCallBackShowNid, nid);
                    if (nid == NID_undef)
                    {
                        // Looks like this critical extension is unknown to OpenSSL, so
                        // processing is done here
                        char txtBuffer[0x1000];
                        int alwaysReturnOid = 0;
                        int txtLen = OBJ_obj2txt(txtBuffer, sizeof(txtBuffer), ext->object,
                                                 alwaysReturnOid);

                        if ((txtLen == (int)strlen(critExtensionOid))
                                && !strncmp(critExtensionOid, txtBuffer, txtLen)
                                && (ext->value->length == sizeof(critExtensionValue))
                                && !memcmp(critExtensionValue, ext->value->data,
                                           ext->value->length))
                        {
                            MLOGD(pki_certprovider_lib, VerifyCallBackCritExtensionHandled,
                                  txtBuffer);
                            foundOurCritExtension = true;
                            // Do not break, so nobody can smuggle another unknown
                            // critical extension
                        }
                        else
                        {
                            MLOGW(pki_certprovider_lib, VerifyCallBackCritExtensionUnhandled,
                                  txtBuffer);
                            noOtherNotProcessedCritExtensions = false;
                        }
                    }
                }
                else
                {
                    MLOGW(pki_certprovider_lib, VerifyCallBackCantGetExtension, lastpos);
                }
                lastpos++;
            }
            retVal = (foundOurCritExtension && noOtherNotProcessedCritExtensions) ? 1 : 0;
        }
        while (lastpos != -1);
    }
    return retVal;
}

}

BoringSslCtxWrapper::BoringSslCtxWrapper()
{
    mCtx.reset(X509_STORE_CTX_new());
}

bool BoringSslCtxWrapper::init(IStore *store, ICertificate *cert, ICertificateChain *chain)
{
    bool res = true;

    if (nullptr != store && nullptr != cert && nullptr != chain)
    {
        //cannot use dynamic_cast with -fno-rtti
        BoringSslStoreWrapper* bsslStore = reinterpret_cast<BoringSslStoreWrapper*>(store);
        BoringSslCertWrapper* bsslCert = reinterpret_cast<BoringSslCertWrapper*>(cert);
        BoringSslCertChainWrapper* bsslCertChain =
                reinterpret_cast<BoringSslCertChainWrapper*>(chain);
        if (X509_STORE_CTX_init(mCtx.get(), bsslStore->get(), bsslCert->get(),
                                bsslCertChain->get()) == 0)
        {
           MLOGW(pki_certprovider_lib, X509StoreCtxError,
                 ERR_error_string(ERR_get_error(), NULL));
           res = false;
        }
    }
    else
    {
        MLOGE(pki_certprovider_lib, NullInputParam);
        res = false;
    }

    return res;
}

CertificateProcessingResult BoringSslCtxWrapper::verify() const
{
    int openSslError = 0;

    X509_STORE_CTX_set_verify_cb(mCtx.get(), verify_callback);

    if (X509_verify_cert(mCtx.get()) == 0)
    {
        openSslError = X509_STORE_CTX_get_error(mCtx.get());
        MLOGW(pki_certprovider_lib, CertVerifyError,
              X509_verify_cert_error_string(openSslError));
    }
    return getVerificationResult(openSslError);
}

void BoringSslCtxWrapper::setCrlStack(ICrlStack *crlStack)
{
    BoringSslCrlStackWrapper* bsslCrlStack = reinterpret_cast<BoringSslCrlStackWrapper*>(crlStack);
    X509_STORE_CTX_set0_crls(mCtx.get(), bsslCrlStack->get());
}

void BoringSslCtxWrapper::cleanup()
{
    X509_STORE_CTX_cleanup(mCtx.get());
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
