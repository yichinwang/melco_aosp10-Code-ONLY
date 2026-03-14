/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BoringSslCrlStackWrapper.h"
#include "MelcoCertProviderLog.h"
#include "BoringSslCrlWrapper.h"

#include <openssl/pem.h>
#include <curl/curl.h>

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

static size_t WriteCallback(void *contents, size_t size, size_t nmemb, void *userp)
{
    size_t appendValue = 0;
    if (size <= SIZE_MAX / nmemb)
    {
        appendValue = size * nmemb;
    }
    ((std::string*)userp)->append((char*)contents, appendValue);
    return appendValue;
}

std::string BoringSslCrlStackWrapper::download(const std::string& url) const {
    CURLcode res;
    std::string readBuffer;
    std::unique_ptr<CURL, decltype(&curl_easy_cleanup)> curl(curl_easy_init(), &curl_easy_cleanup);

    if (curl) {
        MLOGI(pki_certprovider_lib, Url, url.c_str());
        curl_easy_setopt(curl.get(), CURLOPT_URL, url.c_str());
        curl_easy_setopt(curl.get(), CURLOPT_WRITEFUNCTION, WriteCallback);
        curl_easy_setopt(curl.get(), CURLOPT_WRITEDATA, &readBuffer);
        curl_easy_setopt(curl.get(), CURLOPT_FOLLOWLOCATION, 1L);
        curl_easy_setopt(curl.get(), CURLOPT_SSL_VERIFYPEER, 0L);
        curl_easy_setopt(curl.get(), CURLOPT_CONNECTTIMEOUT, 60L);
        curl_easy_setopt(curl.get(), CURLOPT_TIMEOUT, 60L);
        res = curl_easy_perform(curl.get());
        if (res != CURLE_OK)
        {
            MLOGW(pki_certprovider_lib, CurtPerformError, curl_easy_strerror(res));
            readBuffer.clear();
        }
    }
    else
    {
        MLOGE(pki_certprovider_lib, CurlCtxError);
    }

    return readBuffer;
}

bool BoringSslCrlStackWrapper::downloadCrl(const std::vector<std::string>& cdpUrls)
{
    bool crlDownloaded = false;

    mCrlStack.reset(sk_X509_CRL_new_null());
    for (auto& url : cdpUrls)
    {
        std::string data = download(url);
        if (!data.empty())
        {
            MLOGI(pki_certprovider_lib, CrlDownloaded, data.length());
                BoringSslCrlWrapper crl(std::vector<uint8_t>(data.begin(), data.end()));
                X509_CRL *crlRaw = crl.release();
            if (crlRaw != nullptr && sk_X509_CRL_push(mCrlStack.get(), crlRaw) != 0
                    && X509_CRL_up_ref(crlRaw) != 0)
            {
                MLOGI(pki_certprovider_lib, CrlAddedToSk);
                crlDownloaded = true;
            }
        }
        else
        {
            MLOGW(pki_certprovider_lib, UnableToDownloadCrl);
        }
    }

    return crlDownloaded;
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

