/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogCycliclibJNI.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogcyclicclasslib {

/**
 * Initialization procedure once called on native library loading.
 *
 * @param vm [in] pointer to JavaVM objct
 * @param reserved [in] not in use
 * @return JNI_VERSION_1_6: JNI version required for native library, JNI_ERR: failure
 */
extern "C" jint JNI_OnLoad(JavaVM *vm, void *reserved) {
    JNIEnv *env;

    // holding JavaVM
    gJavaVM = vm;

    if (vm->GetEnv((void **) &env, JNI_VERSION_1_6) != JNI_OK) {
        return JNI_ERR; // JNI version not supported.
    }

    // registering JNI native method
    registerLogdogCyclicClassLibJNI(env);

    return JNI_VERSION_1_6;
}

/**
 * Calls initialization procedure of Logdog lib.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) from Java side
 * @param functionId [in] FunctionID
 * @return JNI_TRUE: success, JNI_FALSE: failure
 */
static jboolean nativeInitialize(JNIEnv *env, jobject instance, jint functionId) {

    return 1;
}

/**
 * Calls termination procedure of Logdog lib.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) from Java side
 * @param functionId [in] FunctionID
 * @return JNI_TRUE: success, JNI_FALSE: failure
 */
static jboolean nativeTerminate(JNIEnv *env, jobject instance, jint functionId) {
    return 1;
}

/**
 * Calls log output procedure of Logdog serial log.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) from Java side
 * @param buffId [in] number of buffer
 * @param priority [in] log level
 * @param tag [in] log output tag string
 * @param msg [in] log output message string
 * @return The number of bytes written.
 */
static jint nativePrintlnExt(JNIEnv *env, jobject instance, jint buffId, jint priority, jstring tag, jstring msg) {
    return 1;
}

void registerLogdogCyclicClassLibJNI(JNIEnv *env) {
    const JNINativeMethod logdogSerialExtMethods[] = {
        {"nativePrintlnExt", "(IILjava/lang/String;Ljava/lang/String;)I", (void *)nativePrintlnExt},
    };
    jclass jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogserialclasslib/LogdogSerialExt");
    if (jni_class != nullptr) {
        env->RegisterNatives(jni_class, logdogSerialExtMethods, METHODS_NUM(logdogSerialExtMethods));
    }
}

} // namespace logdogcyclicclasslib
} // namespace ahu
} // namespace mitsubishielectric
