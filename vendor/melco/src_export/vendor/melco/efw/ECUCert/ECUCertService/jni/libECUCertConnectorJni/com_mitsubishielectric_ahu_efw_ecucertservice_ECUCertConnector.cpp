/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "com_mitsubishielectric_ahu_efw_ecucertservice_ECUCertConnector.h"
#include <string>

#include "ECUCert.h"

using namespace com::mitsubishielectric::ahu::libecucertconnector;

/*
 * Class:     com_mitsubishielectric_ahu_appservice_ecucertmgr_EcuKeyManagerConnector
 * Method:    nativeCopyKey
 * Signature: (IILjava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_efw_ecucertservice_ECUCertConnector_nativeCopyKey
  (JNIEnv *env, jclass jobject, jint jappUID, jint jmanagerUID, jstring jalias)
{
    (void)env;
    (void)jobject;

    std::string alias;
    jboolean result = JNI_FALSE;

    ECUCert ecuCertConnector;

    const char *calias= env->GetStringUTFChars(jalias, JNI_FALSE);
    if (nullptr != calias)
    {
        alias = std::string(calias);
        result = (jboolean)ecuCertConnector.copyKey(static_cast<int32_t>(jappUID),
                                                    static_cast<int32_t>(jmanagerUID),
                                                    alias);

        env->ReleaseStringUTFChars(jalias, calias);
    }

    return result;
}

/*
 * Class:     com_mitsubishielectric_ahu_appservice_ecucertmgr_EcuKeyManagerConnector
 * Method:    nativeRestoreKey
 * Signature: (ILjava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_efw_ecucertservice_ECUCertConnector_nativeRestoreKey
  (JNIEnv *env, jclass jobject, jint jmanagerUID, jstring jalias)
{
    (void)env;
    (void)jobject;

    std::string alias;
    jboolean result = JNI_FALSE;

    ECUCert ecuCertConnector;

    const char *calias= env->GetStringUTFChars(jalias, JNI_FALSE);
    if (nullptr != calias)
    {
        alias = std::string(calias);
        result = (jboolean)ecuCertConnector.restoreKey(static_cast<int32_t>(jmanagerUID), alias);

        env->ReleaseStringUTFChars(jalias, calias);
    }

    return result;
}

/*
 * Class:     com_mitsubishielectric_ahu_appservice_ecucertmgr_EcuKeyManagerConnector
 * Method:    nativeStoreKey
 * Signature: (ILjava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_efw_ecucertservice_ECUCertConnector_nativeStoreKey
  (JNIEnv *env, jclass jobject, jint jmanagerUID, jstring jalias)
{
    (void)env;
    (void)jobject;

    std::string alias;
    jboolean result = JNI_FALSE;

    ECUCert ecuCertConnector;

    const char *calias= env->GetStringUTFChars(jalias, JNI_FALSE);
    if (nullptr != calias)
    {
        alias = std::string(calias);

        result = (jboolean)ecuCertConnector.storeKey(static_cast<int32_t>(jmanagerUID), alias);

        env->ReleaseStringUTFChars(jalias, calias);
    }

    return result;
}

/*
 * Class:     com_mitsubishielectric_ahu_appservice_ecucertmgr_ECUCertConnector_nativeRemoveKey
 * Method:    nativeRemoveKey
 * Signature: (Ljava/lang/String;)Z
 */
JNIEXPORT jboolean JNICALL Java_com_mitsubishielectric_ahu_efw_ecucertservice_ECUCertConnector_nativeRemoveKey
  (JNIEnv *env, jclass jobject, jint jmanagerUID, jstring jalias, jboolean jremoveBackupRequired)
{
    (void)env;
    (void)jobject;

    std::string alias;
    jboolean result = JNI_FALSE;

    ECUCert ecuCertConnector;

    const char *calias= env->GetStringUTFChars(jalias, JNI_FALSE);
    if (nullptr != calias)
    {
        alias = std::string(calias);

        result = (jboolean)ecuCertConnector.removeKey(static_cast<int32_t>(jmanagerUID), alias,
                jremoveBackupRequired);

        env->ReleaseStringUTFChars(jalias, calias);
    }

    return result;
}

