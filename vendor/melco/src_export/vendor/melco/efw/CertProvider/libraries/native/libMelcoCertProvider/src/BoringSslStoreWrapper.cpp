/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BoringSslStoreWrapper.h"
#include "MelcoCertProviderLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

bool BoringSslStoreWrapper::enableCheckCrlFlag()
{
    bool res = true;

    if (mStore != nullptr)
    {
        if (X509_STORE_set_flags(mStore.get(), X509_V_FLAG_CRL_CHECK) == 0)
        {
            MLOGE(pki_certprovider_lib, CrlCheckSetError);
            res = false;
        }
    } else {
        MLOGW(pki_certprovider_lib, CertStoreNotLoad);
        res = false;
    }
    return res;
}

bool BoringSslStoreWrapper::loadCertStore(const std::string& pathToStore)
{
    bool res = true;
    mStore.reset(X509_STORE_new());
    if (X509_STORE_load_locations(mStore.get(), NULL, pathToStore.c_str()) == 0)
    {
        MLOGW(pki_certprovider_lib, X509StoreLoadError,
                padLogParameter(pathToStore.c_str(), STORE_PATH_LEN),
                ERR_error_string(ERR_get_error(), NULL));
        mStore.reset();
        res = false;
    }

    if (0 == X509_STORE_set_flags(mStore.get(), X509_V_FLAG_NO_CHECK_TIME))
    {
        MLOGW(pki_certprovider_lib, NoCheckTimeSetError);
    }

    return res;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
