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

    int ret = -1;

    // Calls initialization procedure of Logdog lib
    ret = clog_initialize(functionId, CLOG_MUTEX_LOCK_ON);
    if (ret == -1) {
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

/**
 * Calls log output procedure of Logdog lib for fixed/variable size cyclic log.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) from Java side
 * @param functionId [in] FunctionID
 * @param id [in] ID defined in log format (CSV file)
 * @param data [in] log output data in JSON format
 * @param level [in] log level
 * @return JNI_TRUE: success, JNI_FALSE: failure
 */
static jboolean nativeWrite(JNIEnv *env, jobject instance, jint functionId, jint id, jstring data, jint level) {
    const char *nativeString = nullptr;

    // log data in JSON format
    if (data != nullptr) {
		// getting string in UTF-8 encoding
        nativeString = env->GetStringUTFChars(data, nullptr);
    }

    int ret = -1;
    // Calls log output procedure of Logdog lib for fixed/variable size cyclic log
    ret = clog_write(functionId, id, nativeString, level);

    if (data != nullptr) {
        // Releases data got by GetStringUTFChars()
        env->ReleaseStringUTFChars(data, nativeString);
    }

    if (ret == -1) {
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

/**
 * Calls log output procedure of Logdog lib for binary log.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) from Java side
 * @param functionId [in] FunctionID
 * @param data [in] arbitrary binary data
 * @return JNI_TRUE: success, JNI_FALSE: failure
 */
static jboolean
    nativeBinaryWrite(JNIEnv *env, jobject instance, jint functionId, jobject buffer) {

    void *buf = static_cast<void *>(env->GetDirectBufferAddress(buffer));
    jlong capacity = env->GetDirectBufferCapacity(buffer);

    int ret = -1;

    // Calls log output procedure of Logdog lib for binary log
    ret = clog_write_continuous_binary(functionId, static_cast<const unsigned char*>(buf), static_cast<unsigned int>(capacity));
    if (ret == -1) {
        return JNI_FALSE;
    }
    return JNI_TRUE;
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

    int ret = -1;

    // Calls termination procedure of Logdog lib
    ret = clog_terminate(functionId);
    if (ret == -1) {
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

/**
 * Calls log output procedure of Logdog serial log.
 *
 * @param env [in] JNIEnv interface pointer
 * @param instance [in] pointer to implicit object (this) from Java side
 * @param priority [in] log level
 * @param tag [in] log output tag string
 * @param msg [in] log output message string
 * @return The number of bytes written.
 */
static jint nativePrintln(JNIEnv *env, jobject instance, jint priority, jstring tag, jstring msg) {
    const char *nativeStringTag = nullptr;
    const char *nativeStringMsg = nullptr;

    // log tag
    if (tag != nullptr) {
        // getting string in UTF-8 encoding
        nativeStringTag = env->GetStringUTFChars(tag, nullptr);
    }

    // log msg
    if (msg != nullptr) {
        // getting string in UTF-8 encoding
        nativeStringMsg = env->GetStringUTFChars(msg, nullptr);
    }

    // Calls log output procedure of Logdog lib for serial log
    int ret = logdoglib::__android_logdog_write(priority, nativeStringTag, nativeStringMsg);

    if (tag != nullptr) {
        // Releases tag got by GetStringUTFChars()
        env->ReleaseStringUTFChars(tag, nativeStringTag);
    }

    if (msg != nullptr) {
        // Releases msg got by GetStringUTFChars()
        env->ReleaseStringUTFChars(msg, nativeStringMsg);
    }

    return ret;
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
    const char *nativeStringTag = nullptr;
    const char *nativeStringMsg = nullptr;

    // log tag
    if (tag != nullptr) {
        // getting string in UTF-8 encoding
        nativeStringTag = env->GetStringUTFChars(tag, nullptr);
    }

    // log msg
    if (msg != nullptr) {
        // getting string in UTF-8 encoding
        nativeStringMsg = env->GetStringUTFChars(msg, nullptr);
    }

    // Calls log output procedure of Logdog lib for serial log
    int ret = logdoglib::__android_logdog_ext_write(buffId, priority, nativeStringTag, nativeStringMsg);

    if (tag != nullptr) {
        // Releases tag got by GetStringUTFChars()
        env->ReleaseStringUTFChars(tag, nativeStringTag);
    }

    if (msg != nullptr) {
        // Releases msg got by GetStringUTFChars()
        env->ReleaseStringUTFChars(msg, nativeStringMsg);
    }

    return ret;
}

/**
 * Definitions of JNI native methods called by AbstractLogdogCyclic class.
 * 
 */
static const JNINativeMethod gAbstractLogdogCyclicMethods[] = {
    {"nativeInitialize", "(I)Z", (void *) nativeInitialize},
    {"nativeTerminate",  "(I)Z", (void *) nativeTerminate}
};

/**
 * Definitions of JNI native methods called by LogdogCyclic and FixedLogdogCyclic class.
 */
static const JNINativeMethod gLogdogCyclicMethods[] = {
    {"nativeWrite", "(IILjava/lang/String;I)Z", (void *) nativeWrite}
};

/**
 * Definitions of JNI native methods called by BinaryLogdogCyclic class.
 */
static const JNINativeMethod gBinaryLogdogCyclicMethods[] = {
    {"nativeWrite", "(ILjava/nio/ByteBuffer;)Z", (void *) nativeBinaryWrite}
};

/**
 * Registers JNI native methods.
 *
 * @param env [in] JNIEnv interface pointer
 */
void registerLogdogCyclicClassLibJNI(JNIEnv *env) {
    // Registering methods called by AbstractLogdogCyclic class
    jclass jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogcyclicclasslib/AbstractLogdogCyclic");
    env->RegisterNatives(jni_class, gAbstractLogdogCyclicMethods, METHODS_NUM(gAbstractLogdogCyclicMethods));

    // Registering methods called by LogdogCyclic class
    jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogcyclicclasslib/LogdogCyclic");
    env->RegisterNatives(jni_class, gLogdogCyclicMethods, METHODS_NUM(gLogdogCyclicMethods));

    // Registering methods called by FixedLogdogCyclic class
    jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogcyclicclasslib/FixedLogdogCyclic");
    env->RegisterNatives(jni_class, gLogdogCyclicMethods, METHODS_NUM(gLogdogCyclicMethods));

    // Registering methods called by BinaryLogdogCyclic class
    jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogcyclicclasslib/BinaryLogdogCyclic");
    env->RegisterNatives(jni_class, gBinaryLogdogCyclicMethods, METHODS_NUM(gBinaryLogdogCyclicMethods));

    // Registering methods called by LogdogSerial class
    const JNINativeMethod logdogSerialMethods[] = {
        {"nativePrintln", "(ILjava/lang/String;Ljava/lang/String;)I", (void *)nativePrintln},
    };
    const JNINativeMethod logdogSerialExtMethods[] = {
        {"nativePrintlnExt", "(IILjava/lang/String;Ljava/lang/String;)I", (void *)nativePrintlnExt},
    };
    jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogserialclasslib/LogdogSerial");
    if (jni_class != nullptr) {
        env->RegisterNatives(jni_class, logdogSerialMethods, METHODS_NUM(logdogSerialMethods));
    }
    jni_class = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogserialclasslib/LogdogSerialExt");
    if (jni_class != nullptr) {
        env->RegisterNatives(jni_class, logdogSerialExtMethods, METHODS_NUM(logdogSerialExtMethods));
    }
}

} // namespace logdogcyclicclasslib
} // namespace ahu
} // namespace mitsubishielectric
