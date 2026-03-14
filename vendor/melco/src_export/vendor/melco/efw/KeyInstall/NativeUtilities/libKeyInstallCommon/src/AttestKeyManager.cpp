/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AttestKeyManager.h"
#include <string>
#include <unistd.h>

#ifndef UNIT_TEST
#include <cutils/properties.h>
#endif
#include "KeyInstallCommonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {

static const std::string& keyboxesFilePath = "/mnt/vendor/oemkeys/attest_keys/test_keyboxes.xml";

bool AttestKeyManager::deleteAttestKeyArtifact()
{
    return(m_fio->unlink(keyboxesFilePath) == IOErrorCodes::OK ? true : false);
}

bool AttestKeyManager::isAttestKeyArtifactExists()
{
    bool res = true;
    if (m_fio->access(keyboxesFilePath, F_OK) != IOErrorCodes::OK)
    {
        res = false;
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "AttestKeyManager: File %s doesn't exist!", keyboxesFilePath.c_str());
    }

    return res;
}

bool AttestKeyManager::isAttestKeyInstalled()
{
    bool res = false;
    std::vector<uint8_t> keyBlob;
    res = m_blobMan->generateKey(keyBlob);
    if (res)
    {
        res = m_blobMan->attestKey(keyBlob);
        m_blobMan->deleteKey(keyBlob);
    }

    return res;
}

void AttestKeyManager::setSysProperty(const std::string& propName, const std::string& propValue)
{
    #ifndef UNIT_TEST
    //Attempt to install Attestation key after restart daemon
    int res = property_set(propName.c_str(), propValue.c_str());
    LOGW(GuardWrapperCommon::getGuard().getLogger(),
        "AttestKeyManager: vendor.meaa.install_attest_key property %s",
                                (res == 0) ? "was set!" : "wasn't set!");
    #else
    #define UNUSED(x) (void)(x);
    UNUSED(propName);
    UNUSED(propValue);
    #endif
}

} // libkeyinstallcommon
} // ahu
} // mitsubishielectric
} // com