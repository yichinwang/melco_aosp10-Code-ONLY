#include "LogDecrypter.h"

#include <memory>

#include <openssl/bio.h>
#include <openssl/err.h>
#include <openssl/pem.h>

bool LogDecrypter::decryptKey(const QByteArray &privateKey, const QByteArray &keyEnc, QByteArray &keyDec, QString &errorMsg)
{
    std::unique_ptr<BIO, decltype(&BIO_free)> bio(BIO_new_mem_buf(privateKey.data(), privateKey.size()), BIO_free);
    if (!bio) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }

    std::unique_ptr<RSA, decltype(&RSA_free)> rsa(PEM_read_bio_RSAPrivateKey(bio.get(), nullptr, nullptr, nullptr), RSA_free);
    if (!rsa) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }

    keyDec.resize(keyEnc.size());
    int keyLen = RSA_private_decrypt(keyEnc.size(), (unsigned char *) keyEnc.data(), (unsigned char *) keyDec.data(), rsa.get(), RSA_PKCS1_PADDING);
    if (keyLen < 0) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }
    keyDec.resize(keyLen);

    return true;
}

bool LogDecrypter::decryptLogs(const QByteArray &key, const QByteArray &logsEnc, QByteArray &logsDec, QString &errorMsg)
{
    std::unique_ptr<EVP_CIPHER_CTX, decltype(&EVP_CIPHER_CTX_free)> ctx(EVP_CIPHER_CTX_new(), EVP_CIPHER_CTX_free);
    if (!ctx) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }

    int result = EVP_DecryptInit_ex(ctx.get(), EVP_aes_256_cbc(), nullptr, (unsigned char *) key.data(), (unsigned char *) key.data() + 32);
    if (result != 1) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }

    logsDec.resize(logsEnc.size());
    int logsLen = 0;
    result = EVP_DecryptUpdate(ctx.get(), (unsigned char *) logsDec.data(), &logsLen, (unsigned char *) logsEnc.data(), logsEnc.size());
    if (result != 1) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }

    int logsPadLen = 0;
    result = EVP_DecryptFinal_ex(ctx.get(), (unsigned char *) logsDec.data() + logsLen, &logsPadLen);
    if (result != 1) {
        errorMsg = ERR_error_string(ERR_get_error(), nullptr);
        return false;
    }

    logsDec.resize(logsLen + logsPadLen);
    return true;
}
