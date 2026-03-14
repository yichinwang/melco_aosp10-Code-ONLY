///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    linkservice_jni.cpp
/// @brief   LinkService native layer operation interface.
/// @details LinkService native layer operation interface.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-09
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                            NAME                  DESCRIPTION
/// 2018-06-09                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

#include <jni.h>
#include <stdlib.h>
#include <string.h>
#include <stdio.h>
#include <android_runtime/AndroidRuntime.h>
#include <android/log.h>
#include <assert.h>

#define TAG "linkservice_jni"

#define ERROR(fmt, args...) __android_log_print(ANDROID_LOG_ERROR, TAG, fmt, ##args)
#define WARN(fmt, args...) __android_log_print(ANDROID_LOG_WARN, TAG, fmt, ##args)
#define INFO(fmt, args...) __android_log_print(ANDROID_LOG_INFO, TAG, fmt, ##args)
#define DEBUG(fmt, args...) __android_log_print(ANDROID_LOG_DEBUG, TAG, fmt, ##args)
#define VERBOSE(fmt, args...) __android_log_print(ANDROID_LOG_VERBOSE, TAG, fmt, ##args)

#define JNIREG_CLASS "com/mitsubishielectric/ahu/appservice/smartprojection/projectionservice/phone/LinkNative"

namespace smartprojection_linkservice {

/**
 * (Native method) Switch the USB interface to Designated mode.
 *
 * @param name
 *         Usb name
 * @param mode
 *         usb mode
 *
 * @return Operation result
 */
static int switch_usb_mode(JNIEnv* env, jclass clazz, jstring name, jint mode) {
    DEBUG("%s\n", __FUNCTION__);
    return -1;
}

/**
 * (Native method) Disconnect the device's Vbus to restore the connected device
 * to Device mode.
 *
 * @param name
 *         Usb name
 *
 * @return Operation result
 */
static int reset_usb_vbus(JNIEnv* env, jclass clazz, jstring name) {
    DEBUG("%s\n", __FUNCTION__);
    return -1;
}

// ----------------------------------------------------------------------------

/**
 * JNI registration List.
 */
static JNINativeMethod gMethods[] = {
        { "switchUsbMode", "(Ljava/lang/String;I)I",
                reinterpret_cast<void*>(switch_usb_mode) },
        { "resetUsbVbus", "(Ljava/lang/String;)I",
                reinterpret_cast<void*>(reset_usb_vbus) }
};

/**
 * Register the native method by gMethods
 */
static int registerNativeMethods(JNIEnv* env, const char* className,
        JNINativeMethod* gMethods, int numMethods) {
    jclass clazz;
    clazz = env->FindClass(className);
    if (clazz == NULL) {
        return JNI_FALSE;
    }
    if (env->RegisterNatives(clazz, gMethods, numMethods) < 0) {
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

/**
 * Register the native method.
 */
static int registerNatives(JNIEnv* env) {
    if (!registerNativeMethods(env, JNIREG_CLASS, gMethods,
            sizeof(gMethods) / sizeof(gMethods[0]))) {
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

/**
 * If you want to achieve dynamic registration, this method must achieve dynamic
 * registration work here.
 */
JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* reserved) {
    JNIEnv* env = NULL;
    jint result = -1;

    if (vm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_4) != JNI_OK) {
        return -1;
    }
    assert(env != NULL);

    if (!registerNatives(env)) {
        return -1;
    }
    result = JNI_VERSION_1_4;

    return result;
}

}  // namespace smartprojection_linkservice
