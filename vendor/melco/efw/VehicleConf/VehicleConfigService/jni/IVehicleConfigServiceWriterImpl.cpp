/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IVehicleConfigServiceWriterImpl.h"
#include "IVehicleConfigWriter.h"
#include "libVehicleConfig.h"

#include <nativehelper/ScopedBytes.h>
#include <nativehelper/ScopedUtfChars.h>
#include <string>

namespace vc = com::mitsubishielectric::ahu::vehicleconfig;

static constexpr int ERR_SUCCESS = 0;

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_setByteNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jbyte value)
{
    const ScopedUtfChars keyNative{env, key};
    return vc::IVehicleConfigWriter::create()->setByte(keyNative.c_str(),
                                                       static_cast<uint8_t>(value));
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_setByteArrayNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jbyteArray value)
{
    const ScopedUtfChars keyNative{env, key};
    const ScopedBytesRO arr{env, value};
    return vc::IVehicleConfigWriter::create()->setByteArray(
        keyNative.c_str(), reinterpret_cast<const uint8_t*>(arr.get()), env->GetArrayLength(value));
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_setIntNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jint value)
{
    const ScopedUtfChars keyNative{env, key};
    return vc::IVehicleConfigWriter::create()->setInt(keyNative.c_str(),
                                                      static_cast<int32_t>(value));
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_setStringNative(
    JNIEnv* env,
    jobject,
    jstring key,
    jstring value)
{
    const ScopedUtfChars keyNative{env, key};
    const ScopedUtfChars valueNative{env, value};
    return vc::IVehicleConfigWriter::create()->setString(keyNative.c_str(), valueNative.c_str());
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_initializeAllConfigNative(
    JNIEnv*,
    jobject)
{
    return vc::IVehicleConfigWriter::create()->initializeAllConfig();
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_initNativeResource(
    JNIEnv*,
    jobject)
{
    vc::InitializeLibVehicleConfigLogMessages();
    return ERR_SUCCESS;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_vehicleconfigservice_IVehicleConfigServiceWriterImpl_terminateNativeResource(
    JNIEnv*,
    jobject)
{
    vc::TerminateLibVehicleConfigLogMessages();
    return ERR_SUCCESS;
}
