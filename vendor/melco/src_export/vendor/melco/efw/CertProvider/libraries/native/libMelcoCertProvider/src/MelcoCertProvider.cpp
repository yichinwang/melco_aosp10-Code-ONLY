/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MelcoCertProvider.h"
#include "MelcoCertProviderImpl.h"
#include "CertVerifierImpl.h"
#include "ConfigManager.h"
#include "ConfigReaderImpl.h"
#include "FileOperationWrapper.h"

#include "BoringSslCertWrapper.h"
#include "BoringSslCtxWrapper.h"
#include "BoringSslStoreWrapper.h"
#include "BoringSslCertChainWrapper.h"
#include "BoringSslCrlStackWrapper.h"

#include "MelcoCertProviderLog.h"
#include "libMelcoCommon.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

static void __attribute__ ((constructor)) lib_construct();
static void __attribute__ ((destructor)) lib_destruct();

static void lib_construct()
{
    common::InitializeCommonLogMessages();
    InitializeMcpLogMessages();
}

static void lib_destruct() {
    TerminateMcpLogMessages();
    common::TerminateCommonLogMessages();
}

MelcoCertProvider::MelcoCertProvider()
{
    auto ctx = std::make_unique<BoringSslCtxWrapper>();
    auto store = std::make_unique<BoringSslStoreWrapper>();
    auto cert = std::make_unique<BoringSslCertWrapper>();
    auto chain = std::make_unique<BoringSslCertChainWrapper>();
    auto crlStack = std::make_unique<BoringSslCrlStackWrapper>();
    auto certVerifier = std::make_unique<CertVerifierImpl>(std::move(ctx), std::move(store),
                                                           std::move(cert), std::move(chain),
                                                           std::move(crlStack));

    auto fileOperation = std::make_unique<FileOperationWrapper>();
    auto configReader = std::make_unique<ConfigReaderImpl>(std::move(fileOperation));
    mcpImpl = std::make_unique<MelcoCertProviderImpl>(std::move(certVerifier),
                                                      std::move(configReader));
}

MelcoCertProvider::~MelcoCertProvider()
{
}

bool MelcoCertProvider::init(ConfigType cfg)
{
    mIsProperlyInitialized = mcpImpl->init(cfg);
    return mIsProperlyInitialized;
}

CertificateProcessingResult MelcoCertProvider::verifyCertificateUsingOEMChain(
        const std::vector<uint8_t> &certData) const
{
    CertificateProcessingResult res = CertificateProcessingResult::INTERNAL_ERROR;
    if (mIsProperlyInitialized)
    {
        res = mcpImpl->verifyCertificateUsingOEMChain(certData);
    }
    else
    {
        MLOGE(pki_certprovider_lib, NotInitialized);
    }
    return res;
}

bool MelcoCertProvider::addCertToChain(const std::vector<uint8_t> &certData)
{
    auto res = false;
    if (mIsProperlyInitialized)
    {
        res = mcpImpl->addCertToChain(certData);
    }
    else
    {
        MLOGE(pki_certprovider_lib, NotInitialized);
    }
    return res;
}

bool MelcoCertProvider::setSubjectName(const std::string &subjectName)
{
    auto res = false;
    if (mIsProperlyInitialized)
    {
        res = mcpImpl->setSubjectName(subjectName);
    }
    else
    {
        MLOGE(pki_certprovider_lib, NotInitialized);
    }
    return res;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

