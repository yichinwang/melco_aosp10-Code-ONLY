/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <vector>
#include <stdint.h>

#include "com_mitsubishielectric_ahu_efw_keyinstall_NativeKeyInstallHelper.h"
#include "KeyInstallDaemonCommunication.h"

/*
 * Class:     com_mitsubishielectric_ahu_efw_keyinstall_NativeKeyInstallHelper
 * Method:    nativeGetKeyBlob
 * Signature: (Ljava/lang/String;)[B
 */
JNIEXPORT jbyteArray JNICALL Java_com_mitsubishielectric_ahu_efw_keyinstall_NativeKeyInstallHelper_nativeGetKeyBlob
  (JNIEnv * env, jobject object, jstring packageName)
{
    (void)object;
    std::vector<uint8_t> keyBlob;
    jbyteArray ret = nullptr;

    const char* pName_str = env->GetStringUTFChars(packageName, nullptr);
    if (pName_str != nullptr) {
        if (com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::getKeyBlob(pName_str, keyBlob))
        {
            ret = env->NewByteArray(keyBlob.size());
            env->SetByteArrayRegion (ret, 0, keyBlob.size(), (const jbyte*)keyBlob.data());
        }
    }

    env->ReleaseStringUTFChars(packageName, pName_str);
    return ret;
}

/*
 * Class:     com_mitsubishielectric_ahu_efw_keyinstall_NativeKeyInstallHelper
 * Method:    nativeGetInstalledKeysStatus
 * Signature: ()J
 */
JNIEXPORT jlong JNICALL Java_com_mitsubishielectric_ahu_efw_keyinstall_NativeKeyInstallHelper_nativeGetInstalledKeysStatus
  (JNIEnv * env, jobject object)
{
    (void)env;
    (void)object;
    return com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication::getInstalledKeysStatus();
}
