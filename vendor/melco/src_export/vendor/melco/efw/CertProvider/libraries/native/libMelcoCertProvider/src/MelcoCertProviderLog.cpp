/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MelcoCertProviderLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

void InitializeMcpLogMessages()
{
    const LogMessageFormats mcpLogMessages =
    {
        {mcpLogID::X509StoreLoadError, "Unable to load certificates at %s to store, errno: %s",
            {DisplayTypeString{STORE_PATH_LEN, "param1"}, DisplayTypeString{150, "param2"}}},
        {mcpLogID::X509StoreCtxError, "Unable to initialize STORE CTX, errno: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CertVerifyError, "Certificate verification was failed, errno = %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::UnableToCreateNewBIOBufError, "Unable to create new BIO buf, errno: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::UnableToCreateNewX509Error, "Unable to create new X509 certificate, errno: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::ConfigFileOpenError, "Config file %s was not opened, errno: %s",
            {DisplayTypeString{FILE_NAME_LEN, "param1"}, DisplayTypeString{150, "param2"}}},
        {mcpLogID::SubjectError, "Subject name was not read, errno: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::IssuerError, "Issuer name was not read, errno: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::ConfigInitError, "Config was not initialized %d",
            {DisplayTypeDecInt32{"param1"}}},
        {mcpLogID::SubjectCompareError, "Subject name is invalid"},
        {mcpLogID::IssuerCompareError, "Issuer name is invalid"},
        {mcpLogID::CertVerificationError, "Certificate was not verified, res = %d",
            {DisplayTypeDecInt32{"param1"}}},
        {mcpLogID::CertVerificationSuccess, "Certificate chain verification success, res = %d",
            {DisplayTypeDecInt32{"param1"}}},
        {mcpLogID::NotInitialized, "MelcoCertProvider not properly initialized"},
        {mcpLogID::NoCheckTimeSetError, "Unable to set X509_V_FLAG_NO_CHECK_TIME"},
        {mcpLogID::CrlCheckSetError, "Unable to set X509_V_FLAG_CRL_CHECK"},
        {mcpLogID::CertVerifierInitError, "CertVerifier was not initialized %d",
            {DisplayTypeDecInt32{"param1"}}},
        {mcpLogID::CertSetError, "Certificate was not set"},
        {mcpLogID::CertProviderImplNotInitialized, "MelcoCertProviderImpl not properly initialized"},
        {mcpLogID::CfgIssuerName, "Cfg Issuer name: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CfgSubjectName, "Cfg Subject name: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CertIssuerName, "Cert Issuer name: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CertSubjectName, "Cert Subject name: %s",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CertNotCreate, "Certificate was not created"},
        {mcpLogID::NullInputParam, "One of input param are null"},
        {mcpLogID::CertStoreNotLoad, "Cert Store was not loaded"},
        {mcpLogID::CertStoreLoadError, "Cert Store load error"},
        {mcpLogID::CertVerifierNotInitialized, "CertVerifierImpl not properly initialized"},
        {mcpLogID::CertProviderInit, "CertProvider successfully initialized"},
        {mcpLogID::CertSetSuccess, "Certificate successfully set"},
        {mcpLogID::IssuerCompareSuccess, "Issuer Name of leaf certificate successfully verified"},
        {mcpLogID::SubjectCompareSuccess, "Subject Name of leaf certificate successfully verified"},
        {mcpLogID::CertAddError, "Certificate add failed"},
        {mcpLogID::Url, "url: %s", {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CurlCtxError, "curl_easy_init error"},
        {mcpLogID::UnableToCreateNewCRLBIOBufError, "Unable to create new BIO buf, errno: %s",
                    {DisplayTypeString{150, "param1"}}},
        {mcpLogID::UnableToCreateNewCRLX509Error, "Unable to create new X509 CRL, errno: %s",
                    {DisplayTypeString{150, "param1"}}},
        {mcpLogID::CrlDownloaded, "CRL downloaded. Data length: %d",
                    {DisplayTypeDecInt32{"param1"}}},
        {mcpLogID::CrlAddedToSk, "CRL successfully added to stack"},
        {mcpLogID::UnableToDownloadCrl, "Unable to download CRL"},
        {mcpLogID::CurtPerformError, "curl_easy_perform() failed: %s",
                    {DisplayTypeString{150, "param1"}}},
        {mcpLogID::VerifyCallBackShowSubjectAndError, "Verify callback: subject (%s), verify error (%d)",
                    {DisplayTypeString{150, "param1"}, DisplayTypeDecInt32{"param2"}}},
        {mcpLogID::VerifyCallBackShowNid, "Verify callback: NID (%d)",
            {DisplayTypeDecInt32{"param1"}}},
        {mcpLogID::VerifyCallBackCritExtensionHandled, "Verify callback: recognized critical extension (%s)",
            {DisplayTypeString{150, "param1"}}},
        {mcpLogID::VerifyCallBackCritExtensionUnhandled, "Verify callback: not recognized critical extension (%s)",
                {DisplayTypeString{150, "param1"}}},
        {mcpLogID::VerifyCallBackCantGetExtension, "Verify callback: can not get extension %d",
            {DisplayTypeDecInt32{"param1"}}},
    };

    InitializeFunctionID(pki_certprovider_lib, mcpLogMessages);
}

void TerminateMcpLogMessages()
{
    TerminateFunctionID(pki_certprovider_lib);
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
