/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*
 * Created by Dmytro Shevchenko on 17-JUL-2020
 */

#include <jni.h>
#include <string>

#ifdef __cplusplus
extern "C" {
#endif

jint JNI_OnLoad(JavaVM* jvm, void*) { return JNI_VERSION_1_6; }

void JNI_OnUnload(JavaVM* jvm, void*) {}

JNIEXPORT void JNICALL Java_com_mitsubishielectric_ahu_efw_usbcomplianceservice_UsbComplianceService_initNativeResource(
        JNIEnv *, jobject)
        {
        }

JNIEXPORT void JNICALL Java_com_mitsubishielectric_ahu_efw_usbcomplianceservice_UsbComplianceService_terminateNativeResource(
        JNIEnv *, jobject)
        {
        }

int onErrorEvent(std::string){}

#ifdef __cplusplus
}
#endif
