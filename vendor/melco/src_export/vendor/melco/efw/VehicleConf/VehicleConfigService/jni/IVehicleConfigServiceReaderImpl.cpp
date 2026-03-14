/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IVehicleConfigServiceReaderImpl.h"
#include "IVehicleConfigReader.h"
#include "libVehicleConfig.h"

#include <memory>
#include <nativehelper/ScopedBytes.h>
#include <nativehelper/ScopedUtfChars.h>
#include <string>

namespace vc = com::mitsubishielectric::ahu::vehicleconfig;

static constexpr int ERR_SUCCESS = 0;
static constexpr int ERR_FAILED = -1;

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_getByteNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jobject value)
{
    int ret = ERR_FAILED;
    jclass cls = env->GetObjectClass(value);
    if (cls) {
        jfieldID jfid = env->GetFieldID(cls, "value", "B");
        if (jfid) {
            uint8_t val = 0;
            const ScopedUtfChars keyNative{env, key};
            if (const char* keyStr = keyNative.c_str()) {
                ret = vc::IVehicleConfigReader::create()->getByte(keyStr, val);
                if (ret == ERR_SUCCESS) {
                    env->SetByteField(value, jfid, static_cast<jbyte>(val));
                }
            }
        }
    }
    return ret;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_getByteArrayNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jbyteArray value)
{
    int ret = ERR_FAILED;
    const ScopedUtfChars keyNative{env, key};

    jsize len = env->GetArrayLength(value);
    auto arr = std::make_unique<uint8_t[]>(len);

    if (const char* keyStr = keyNative.c_str()) {
        ret = vc::IVehicleConfigReader::create()->getByteArray(keyStr, arr.get());

        if (ret == ERR_SUCCESS) {
            env->SetByteArrayRegion(value, 0, len, reinterpret_cast<const jbyte*>(arr.get()));
        }
    }
    return ret;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_getIntNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jobject value)
{
    int ret = ERR_FAILED;
    jclass cls = env->GetObjectClass(value);
    if (cls) {
        jfieldID jfid = env->GetFieldID(cls, "value", "I");
        if (jfid) {
            int32_t val = 0;
            const ScopedUtfChars keyNative{env, key};
            if (const char* keyStr = keyNative.c_str()) {
                ret = vc::IVehicleConfigReader::create()->getInt(keyStr, val);
                if (ret == ERR_SUCCESS) {
                    env->SetIntField(value, jfid, static_cast<jint>(val));
                }
            }
        }
    }
    return ret;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_getStringNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jobject value)
{
    int ret = ERR_FAILED;
    jclass cls = env->GetObjectClass(value);
    if (cls) {
        jfieldID jfid = env->GetFieldID(cls, "value", "Ljava/lang/String;");
        if (jfid) {
            const ScopedUtfChars keyNative{env, key};
            std::string valueNative;
            if (const char* keyStr = keyNative.c_str()) {
                ret = vc::IVehicleConfigReader::create()->getString(keyStr, valueNative);
                if (ret == ERR_SUCCESS) {
                    jstring val = env->NewStringUTF(valueNative.c_str());
                    if (val) {
                        env->SetObjectField(value, jfid, val);
                    }
                }
            }
        }
    }
    return ret;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_getValueSizeInBytesNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jobject value)
{
    int ret = ERR_FAILED;
    jclass cls = env->GetObjectClass(value);
    if (cls) {
        jfieldID jfid = env->GetFieldID(cls, "value", "I");
        if (jfid) {
            size_t val = 0;
            const ScopedUtfChars keyNative{env, key};
            if (const char* keyStr = keyNative.c_str()) {
                ret = vc::IVehicleConfigReader::create()->getValueSizeInBytes(keyStr, val);
                if (ret == ERR_SUCCESS) {
                    env->SetIntField(value, jfid, static_cast<jint>(val));
                }
            }
        }
    }
    return ret;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_initNativeResource(
    JNIEnv*,
    jobject)
{
    vc::InitializeLibVehicleConfigLogMessages();
    return ERR_SUCCESS;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceReaderImpl_terminateNativeResource(
    JNIEnv*,
    jobject)
{
    vc::TerminateLibVehicleConfigLogMessages();
    return ERR_SUCCESS;
}
