/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "main.h"

#include "IVehicleInfoClient.h"

#include <memory>
#include <string>
#include <vector>

namespace vilib = com::mitsubishielectric::ahu::vehicleinfo;
namespace vicommon = com::mitsubishielectric::ahu::vehicleinfo::common;

static std::unique_ptr<vilib::IVehicleInfoClient> gVehicleInfoClient;

static std::string jStringToStdString(JNIEnv* env, jstring string) {
    std::string result;
    const char* utf = env->GetStringUTFChars(string, nullptr);
    result = std::string(utf, env->GetStringUTFLength(string));
    env->ReleaseStringUTFChars(string, utf);
    return result;
}

jint JNI_OnLoad(JavaVM* jvm, void*)
{
    JNIEnv* env;
    if (jvm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        return JNI_ERR;
    }

    gVehicleInfoClient = vilib::IVehicleInfoClient::create();

    return JNI_VERSION_1_6;
}

void JNI_OnUnload(JavaVM*, void*)
{

}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcavariantinfoservice_FcaVariantInfoService_readCanSignalByte(JNIEnv* env,
                                                                                                        jobject,
                                                                                                        jstring channelName,
                                                                                                        jstring frameName,
                                                                                                        jstring signalName,
                                                                                                        jobject value)
{
    std::vector<uint8_t> data;
    vicommon::GetResponseStatus status;
    std::string channelNameStd;
    std::string frameNameStd;
    std::string signalNameStd;

    if (gVehicleInfoClient == nullptr) {
        return -1;
    }

    channelNameStd = jStringToStdString(env, channelName);
    frameNameStd = jStringToStdString(env, frameName);
    signalNameStd = jStringToStdString(env, signalName);

    status = gVehicleInfoClient->get(channelNameStd, frameNameStd, signalNameStd, data);
    if ((status == vicommon::GetResponseStatus::OK) && (data.size() > 0)) {
        jclass cls = env->GetObjectClass(value);
        if (cls) {
            jfieldID jfid = env->GetFieldID(cls, "value", "B");
            if (jfid) {
                env->SetByteField(value, jfid, static_cast<jbyte>(data[0]));
            }
        }
    }

    return (int) status;
}


