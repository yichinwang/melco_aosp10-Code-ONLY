/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdio.h>
#include <vector>
#include <string>

#include "MelcoCertProvider.h"
#include "MelcoCertProviderTypes.h"
#include "com_mitsubishielectric_ahu_efw_melcocertprovider_MelcoCertProvider.h"
#include "MelcoCertProvidersRegistry.h"

using namespace com::mitsubishielectric::ahu::mcp;

static MelcoCertProvidersRegistry melcoCertProviders;

JNIEXPORT jlong JNICALL Java_com_mitsubishielectric_ahu_efw_melcocertprovider_MelcoCertProvider_nativeInit
  (JNIEnv* env, jclass obj, jint cfgType)
{
    (void) env;
    (void) obj;
    MelcoCertProvider* pMcp = nullptr;
    int64_t handle = melcoCertProviders.createMelcoCertProvider();
    pMcp = melcoCertProviders.getMelcoCertProvider(handle);
    if (nullptr != pMcp) {
        if (!pMcp->init(static_cast<ConfigType>(cfgType))) {
            melcoCertProviders.destroyMelcoCertProvider(handle);
            handle = 0;
        }
    }
    return handle;
}

JNIEXPORT void JNICALL Java_com_mitsubishielectric_ahu_efw_melcocertprovider_MelcoCertProvider_nativeFinalize
  (JNIEnv* env, jclass obj, jlong handle)
{
    (void) env;
    (void) obj;
    melcoCertProviders.destroyMelcoCertProvider(handle);
}

JNIEXPORT jint JNICALL Java_com_mitsubishielectric_ahu_efw_melcocertprovider_MelcoCertProvider_nativeVerifyCert
  (JNIEnv* env, jclass obj, jlong handle, jbyteArray cert)
{
    (void) env;
    (void) obj;
    MelcoCertProvider* pMcp = nullptr;
    CertificateProcessingResult res = CertificateProcessingResult::INTERNAL_ERROR;
    const jsize jbmem_len = env->GetArrayLength(cert);
    jbyte* jbmem = env->GetByteArrayElements(cert, nullptr);
    if (jbmem_len >= 0) {
        std::vector<uint8_t> cert_data(&jbmem[0], &jbmem[jbmem_len]);
        pMcp = melcoCertProviders.getMelcoCertProvider(handle);
        if (nullptr != pMcp) {
            res = pMcp->verifyCertificateUsingOEMChain(cert_data);
        }
        if (jbmem != nullptr) {
            env->ReleaseByteArrayElements(cert, jbmem, JNI_ABORT);
        }
    }
    return static_cast<jint>(res);
}

JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_efw_melcocertprovider_MelcoCertProvider_nativeAddCertToChain
  (JNIEnv* env, jclass obj, jlong handle, jbyteArray cert)
{
    (void) env;
    (void) obj;
    MelcoCertProvider* pMcp = nullptr;
    jboolean res = JNI_FALSE;
    const jsize jbmem_len = env->GetArrayLength(cert);
    jbyte* jbmem = env->GetByteArrayElements(cert, nullptr);
    if (jbmem_len >= 0) {
        std::vector<uint8_t> cert_data(&jbmem[0], &jbmem[jbmem_len]);
        pMcp = melcoCertProviders.getMelcoCertProvider(handle);
        if (nullptr != pMcp) {
            res = pMcp->addCertToChain(cert_data);
        }
        if (jbmem != nullptr) {
            env->ReleaseByteArrayElements(cert, jbmem, JNI_ABORT);
        }
    }
    return res;
}

JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_efw_melcocertprovider_MelcoCertProvider_nativeSetSubjectName
  (JNIEnv* env, jclass obj, jlong handle, jstring subjectName)
{
    (void) env;
    (void) obj;
    MelcoCertProvider* pMcp = nullptr;
    jboolean res = JNI_FALSE;
    const char* str = env->GetStringUTFChars(subjectName, nullptr);
    pMcp = melcoCertProviders.getMelcoCertProvider(handle);
    if (nullptr != pMcp) {
        res = pMcp->setSubjectName(std::string(str));
    }
    if (str != nullptr) {
        env->ReleaseStringUTFChars(subjectName, nullptr);
    }
    return res;
}
